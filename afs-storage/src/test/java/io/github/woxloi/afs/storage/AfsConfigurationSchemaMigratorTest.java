package io.github.woxloi.afs.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

public final class AfsConfigurationSchemaMigratorTest {

    @Test
    void returnsCurrentSchemaDocumentUnchangedAfterValidation() {
        String yaml = document("0.1");
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator("0.1", List.of());

        assertEquals(yaml, migrator.migrate(yaml));
    }

    @Test
    void executesAnExplicitMultiStepMigrationChain() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator(
                        "0.1",
                        List.of(
                                migration("0.0", "0.05"),
                                migration("0.05", "0.1")
                        )
                );

        String migrated = migrator.migrate(document("0.0"));

        assertEquals(document("0.1"), migrated);
    }

    @Test
    void reportsMissingPathUsingUnsupportedSchemaDiagnostic() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator("0.1", List.of());

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> migrator.migrate(document("0.0"))
        );

        assertEquals(ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA, exception.kind());
        assertEquals(
                "No schema migration registered from AFS schema version: 0.0",
                exception.getMessage()
        );
    }

    @Test
    void rejectsAmbiguousNextSteps() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator(
                        "0.1",
                        List.of(
                                migration("0.0", "0.05"),
                                migration("0.0", "0.1")
                        )
                );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate(document("0.0"))
        );

        assertEquals(ConfigurationMigrationFailureKind.AMBIGUOUS_PATH, exception.kind());
    }

    @Test
    void rejectsCycles() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator(
                        "0.2",
                        List.of(
                                migration("0.0", "0.1"),
                                migration("0.1", "0.0")
                        )
                );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate(document("0.0"))
        );

        assertEquals(ConfigurationMigrationFailureKind.CYCLE, exception.kind());
        assertEquals(
                "Schema migration cycle detected at version: 0.0",
                exception.getMessage()
        );
    }

    @Test
    void rejectsOutputWithUnexpectedTargetVersion() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator(
                        "0.1",
                        List.of(new AfsSchemaMigration(
                                "0.0",
                                "0.1",
                                ignored -> document("0.05")
                        ))
                );

        ConfigurationMigrationException exception = assertThrows(
                ConfigurationMigrationException.class,
                () -> migrator.migrate(document("0.0"))
        );

        assertEquals(ConfigurationMigrationFailureKind.INVALID_OUTPUT, exception.kind());
    }

    @Test
    void rejectsOutputThatTheCurrentCodecCannotRead() {
        AfsConfigurationSchemaMigrator migrator =
                new AfsConfigurationSchemaMigrator(
                        "0.1",
                        List.of(new AfsSchemaMigration(
                                "0.0",
                                "0.1",
                                ignored -> """
                                        schemaVersion: '0.1'
                                        firearms:
                                          - id: invalid-id
                                            fireRatePerSecond: 10
                                            magazineCapacity: 30
                                        """
                        ))
                );

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> migrator.migrate(document("0.0"))
        );

        assertEquals(ConfigurationReadFailureKind.INVALID_SCHEMA, exception.kind());
    }

    private static AfsSchemaMigration migration(String source, String target) {
        return new AfsSchemaMigration(
                source,
                target,
                yaml -> yaml.replace("schemaVersion: '" + source + "'", "schemaVersion: '" + target + "'")
        );
    }

    private static String document(String schemaVersion) {
        return """
                schemaVersion: '%s'
                firearms: []
                """.formatted(schemaVersion);
    }
}
