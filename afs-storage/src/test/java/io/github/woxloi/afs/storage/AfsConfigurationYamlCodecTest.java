package io.github.woxloi.afs.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.util.List;
import org.junit.jupiter.api.Test;

public final class AfsConfigurationYamlCodecTest {
    private final AfsConfigurationYamlCodec codec = new AfsConfigurationYamlCodec();

    @Test
    void roundTripPreservesValuesAndOrder() {
        AfsConfiguration source = new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        firearm("carbine", 10.0, 30),
                        firearm("pistol", 3.5, 12)
                )
        );

        String yaml = codec.write(source);

        assertEquals(source, codec.read(yaml));
        assertEquals("schemaVersion: '0.1'", yaml.lines().findFirst().orElseThrow());
    }

    @Test
    void readsDocumentedMinimalShape() {
        AfsConfiguration configuration = codec.read("""
                schemaVersion: '0.1'
                firearms:
                  - id: carbine
                    fireRatePerSecond: 10.0
                    magazineCapacity: 30
                """);

        assertEquals("0.1", configuration.schemaVersion().value());
        assertEquals(firearm("carbine", 10.0, 30), configuration.firearms().getFirst());
    }

    @Test
    void rejectsUnsupportedSchemaVersionsBeforeDecodingFirearms() {
        for (String schemaVersion : List.of("0.2", "1.0", "future")) {
            ConfigurationReadException exception = assertThrows(
                    ConfigurationReadException.class,
                    () -> codec.read("""
                            schemaVersion: '%s'
                            firearms: not-a-list
                            """.formatted(schemaVersion))
            );

            assertEquals(ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA, exception.kind());
            assertEquals(
                    "Unsupported AFS schema version: " + schemaVersion,
                    exception.getMessage()
            );
        }
    }

    @Test
    void rejectsUnsupportedSchemaVersionsWhenWriting() {
        AfsConfiguration configuration = new AfsConfiguration(
                new AfsSchemaVersion("0.2"),
                List.of(firearm("carbine", 10.0, 30))
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> codec.write(configuration)
        );

        assertEquals("Unsupported AFS schema version: 0.2", exception.getMessage());
    }

    @Test
    void distinguishesMalformedYaml() {
        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("schemaVersion: [unterminated")
        );

        assertEquals(ConfigurationReadFailureKind.MALFORMED_YAML, exception.kind());
    }

    @Test
    void distinguishesUnknownFields() {
        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("""
                        schemaVersion: '0.1'
                        firearms: []
                        unexpected: true
                        """)
        );

        assertEquals(ConfigurationReadFailureKind.UNKNOWN_FIELD, exception.kind());
        assertEquals("Unknown field: root.unexpected", exception.getMessage());
    }

    @Test
    void rejectsMissingRequiredFields() {
        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("schemaVersion: '0.1'\n")
        );

        assertEquals(ConfigurationReadFailureKind.INVALID_SCHEMA, exception.kind());
        assertEquals("root.firearms is required", exception.getMessage());
    }

    @Test
    void rejectsDuplicateIdsAndInvalidValues() {
        ConfigurationReadException duplicate = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("""
                        schemaVersion: '0.1'
                        firearms:
                          - id: carbine
                            fireRatePerSecond: 10
                            magazineCapacity: 30
                          - id: carbine
                            fireRatePerSecond: 8
                            magazineCapacity: 20
                        """)
        );
        assertEquals(ConfigurationReadFailureKind.INVALID_SCHEMA, duplicate.kind());
        assertEquals(true, duplicate.getMessage().contains("Duplicate firearm identifier"));

        ConfigurationReadException invalid = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("""
                        schemaVersion: '0.1'
                        firearms:
                          - id: bad-id
                            fireRatePerSecond: 0
                            magazineCapacity: 30
                        """)
        );
        assertEquals(ConfigurationReadFailureKind.INVALID_SCHEMA, invalid.kind());
    }

    @Test
    void acceptsMaximumJavaIntMagazineCapacity() {
        AfsConfiguration configuration = codec.read("""
                schemaVersion: '0.1'
                firearms:
                  - id: carbine
                    fireRatePerSecond: 10
                    magazineCapacity: 2147483647
                """);

        assertEquals(
                Integer.MAX_VALUE,
                configuration.firearms().getFirst().magazineCapacity()
        );
    }

    @Test
    void rejectsNonPositiveFractionalAndOutOfRangeMagazineCapacity() {
        for (String capacity : List.of("0", "-1", "12.5", "4294967297")) {
            ConfigurationReadException exception = assertThrows(
                    ConfigurationReadException.class,
                    () -> codec.read("""
                            schemaVersion: '0.1'
                            firearms:
                              - id: carbine
                                fireRatePerSecond: 10
                                magazineCapacity: %s
                            """.formatted(capacity))
            );

            assertEquals(ConfigurationReadFailureKind.INVALID_SCHEMA, exception.kind());
            assertEquals(
                    "root.firearms[0].magazineCapacity must be a positive integer within the Java int range",
                    exception.getMessage()
            );
        }
    }

    @Test
    void rejectsUnknownFirearmFields() {
        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> codec.read("""
                        schemaVersion: '0.1'
                        firearms:
                          - id: carbine
                            fireRatePerSecond: 10
                            magazineCapacity: 30
                            damage: 5
                        """)
        );

        assertEquals(ConfigurationReadFailureKind.UNKNOWN_FIELD, exception.kind());
        assertEquals("Unknown field: root.firearms[0].damage", exception.getMessage());
    }

    private static FirearmDefinition firearm(String id, double fireRate, int capacity) {
        return new FirearmDefinition(new FirearmId(id), fireRate, capacity);
    }
}
