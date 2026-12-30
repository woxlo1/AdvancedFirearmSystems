package io.github.woxloi.afs.storage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * Executes only explicitly registered AFS YAML schema migrations.
 *
 * <p>This class is migration infrastructure. It does not add support for any
 * schema version until a caller registers an explicit transformation.</p>
 */
public final class AfsConfigurationSchemaMigrator {
    private final String currentSchemaVersion;
    private final AfsConfigurationYamlCodec codec;
    private final Map<String, List<AfsSchemaMigration>> migrationsBySource;

    public AfsConfigurationSchemaMigrator(
            String currentSchemaVersion,
            Collection<AfsSchemaMigration> migrations
    ) {
        this.currentSchemaVersion = requireVersion(currentSchemaVersion);
        Objects.requireNonNull(migrations, "migrations");
        Map<String, List<AfsSchemaMigration>> grouped = new HashMap<>();
        for (AfsSchemaMigration migration : migrations) {
            Objects.requireNonNull(migration, "migration");
            grouped.computeIfAbsent(migration.sourceVersion(), ignored -> new ArrayList<>())
                    .add(migration);
        }
        grouped.replaceAll((source, values) -> List.copyOf(values));
        this.migrationsBySource = Map.copyOf(grouped);
        this.codec = new AfsConfigurationYamlCodec();
    }

    /**
     * Migrates a YAML document to the configured current schema.
     *
     * <p>A document already at the current schema is validated and returned
     * unchanged. An unknown source schema is never interpreted using the
     * current schema rules.</p>
     *
     * @param yaml source YAML document
     * @return migrated and validated YAML document
     */
    public String migrate(String yaml) {
        Objects.requireNonNull(yaml, "yaml");
        String schemaVersion = readSchemaVersion(yaml);
        if (currentSchemaVersion.equals(schemaVersion)) {
            codec.read(yaml);
            return yaml;
        }

        Set<String> visitedVersions = new HashSet<>();
        String document = yaml;
        while (!currentSchemaVersion.equals(schemaVersion)) {
            if (!visitedVersions.add(schemaVersion)) {
                throw new ConfigurationMigrationException(
                        ConfigurationMigrationFailureKind.CYCLE,
                        "Schema migration cycle detected at version: " + schemaVersion
                );
            }

            List<AfsSchemaMigration> candidates =
                    migrationsBySource.getOrDefault(schemaVersion, List.of());
            if (candidates.isEmpty()) {
                throw new ConfigurationReadException(
                        ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA,
                        "No schema migration registered from AFS schema version: "
                                + schemaVersion
                );
            }
            if (candidates.size() > 1) {
                throw new ConfigurationMigrationException(
                        ConfigurationMigrationFailureKind.AMBIGUOUS_PATH,
                        "Multiple schema migrations are registered from AFS schema version: "
                                + schemaVersion
                );
            }

            AfsSchemaMigration migration = candidates.getFirst();
            document = migration.transform(document);
            if (document == null || document.isBlank()) {
                throw new ConfigurationMigrationException(
                        ConfigurationMigrationFailureKind.INVALID_OUTPUT,
                        "Schema migration "
                                + migration.sourceVersion()
                                + " -> "
                                + migration.targetVersion()
                                + " produced an empty document"
                );
            }

            String nextVersion = readSchemaVersion(document);
            if (!migration.targetVersion().equals(nextVersion)) {
                throw new ConfigurationMigrationException(
                        ConfigurationMigrationFailureKind.INVALID_OUTPUT,
                        "Schema migration "
                                + migration.sourceVersion()
                                + " -> "
                                + migration.targetVersion()
                                + " produced schema version "
                                + nextVersion
                );
            }
            schemaVersion = nextVersion;
        }

        codec.read(document);
        return document;
    }

    private static String readSchemaVersion(String yaml) {
        final Object document;
        try {
            LoaderOptions loaderOptions = new LoaderOptions();
            loaderOptions.setAllowDuplicateKeys(false);
            document = new Yaml(new SafeConstructor(loaderOptions)).load(yaml);
        } catch (RuntimeException exception) {
            throw new ConfigurationReadException(
                    ConfigurationReadFailureKind.MALFORMED_YAML,
                    "Malformed YAML configuration",
                    exception
            );
        }

        if (!(document instanceof Map<?, ?> root)) {
            throw new ConfigurationReadException(
                    ConfigurationReadFailureKind.INVALID_SCHEMA,
                    "root document must be a mapping"
            );
        }
        Object schemaVersion = root.get("schemaVersion");
        if (!(schemaVersion instanceof String value) || value.isBlank()) {
            throw new ConfigurationReadException(
                    ConfigurationReadFailureKind.INVALID_SCHEMA,
                    "root.schemaVersion must be a nonblank string"
            );
        }
        return value;
    }

    private static String requireVersion(String value) {
        Objects.requireNonNull(value, "currentSchemaVersion");
        if (value.isBlank()) {
            throw new IllegalArgumentException("currentSchemaVersion must not be blank");
        }
        return value;
    }
}
