package io.github.woxloi.afs.migration.crackshot;

import io.github.woxloi.afs.migration.api.MigrationSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * Safely parses a CrackShot-style source YAML document without converting it.
 */
public final class CrackShotDocumentParser {
    private final Yaml yaml;

    public CrackShotDocumentParser() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        yaml = new Yaml(new SafeConstructor(options));
    }

    /**
     * Parses a source document whose root maps weapon IDs to nested configuration maps.
     *
     * @param sourceYaml source YAML text
     * @return immutable source document with version scope Unknown
     * @throws CrackShotDocumentReadException when YAML or structure is invalid
     */
    public CrackShotDocument parse(String sourceYaml) {
        if (sourceYaml == null) {
            throw invalid("Source YAML must not be null");
        }

        final Object root;
        try {
            root = yaml.load(sourceYaml);
        } catch (RuntimeException exception) {
            throw new CrackShotDocumentReadException(
                    CrackShotDocumentReadFailureKind.MALFORMED_YAML,
                    "Malformed CrackShot YAML",
                    exception
            );
        }

        if (!(root instanceof Map<?, ?> values)) {
            throw invalid("CrackShot root document must be a mapping of weapon IDs");
        }

        List<CrackShotWeaponDocument> weapons = new ArrayList<>();
        for (Map.Entry<?, ?> entry : values.entrySet()) {
            if (!(entry.getKey() instanceof String id) || id.isBlank()) {
                throw invalid("CrackShot weapon IDs must be nonblank strings");
            }
            if (!(entry.getValue() instanceof Map<?, ?> fields)) {
                throw invalid("CrackShot weapon '" + id + "' must contain a mapping");
            }
            try {
                weapons.add(new CrackShotWeaponDocument(id, ImmutableSourceValues.copyMap(fields)));
            } catch (IllegalArgumentException exception) {
                throw new CrackShotDocumentReadException(
                        CrackShotDocumentReadFailureKind.INVALID_STRUCTURE,
                        "CrackShot weapon '" + id + "' contains invalid nested values",
                        exception
                );
            }
        }

        return new CrackShotDocument(
                new MigrationSource("CrackShot", "Unknown"),
                weapons
        );
    }

    private static CrackShotDocumentReadException invalid(String message) {
        return new CrackShotDocumentReadException(
                CrackShotDocumentReadFailureKind.INVALID_STRUCTURE,
                message
        );
    }
}
