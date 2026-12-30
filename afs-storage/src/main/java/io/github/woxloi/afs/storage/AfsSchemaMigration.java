package io.github.woxloi.afs.storage;

import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * One explicitly registered transformation between exact AFS schema versions.
 *
 * @param sourceVersion exact input schema version
 * @param targetVersion exact output schema version
 * @param transformer YAML transformation function
 */
public record AfsSchemaMigration(
        String sourceVersion,
        String targetVersion,
        UnaryOperator<String> transformer
) {
    public AfsSchemaMigration {
        requireVersion(sourceVersion, "sourceVersion");
        requireVersion(targetVersion, "targetVersion");
        if (sourceVersion.equals(targetVersion)) {
            throw new IllegalArgumentException("sourceVersion and targetVersion must differ");
        }
        Objects.requireNonNull(transformer, "transformer");
    }

    /**
     * Applies this explicitly registered transformation.
     *
     * @param yaml input YAML document
     * @return transformed YAML document
     */
    public String transform(String yaml) {
        Objects.requireNonNull(yaml, "yaml");
        try {
            return transformer.apply(yaml);
        } catch (ConfigurationMigrationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ConfigurationMigrationException(
                    ConfigurationMigrationFailureKind.INVALID_OUTPUT,
                    "Schema migration "
                            + sourceVersion
                            + " -> "
                            + targetVersion
                            + " failed while transforming the document",
                    exception
            );
        }
    }

    private static void requireVersion(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
