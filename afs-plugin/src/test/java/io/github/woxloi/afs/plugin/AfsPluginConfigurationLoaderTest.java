package io.github.woxloi.afs.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.storage.ConfigurationReadException;
import io.github.woxloi.afs.storage.ConfigurationReadFailureKind;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AfsPluginConfigurationLoaderTest {
    private final AfsPluginConfigurationLoader loader = new AfsPluginConfigurationLoader();

    @Test
    void createsAndLoadsDefaultWhenConfigurationIsMissing(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("config.yml");
        AtomicBoolean defaultWritten = new AtomicBoolean();

        AfsConfiguration configuration = loader.load(path, () -> {
            defaultWritten.set(true);
            Files.writeString(path, validConfiguration(), StandardCharsets.UTF_8);
        });

        assertTrue(defaultWritten.get());
        assertEquals("training_carbine", configuration.firearms().getFirst().id().value());
        assertTrue(Files.exists(path));
    }

    @Test
    void preservesExistingConfigurationWithoutCallingDefaultWriter(
            @TempDir Path tempDir
    ) throws IOException {
        Path path = tempDir.resolve("config.yml");
        String existing = validConfiguration().replace("training_carbine", "existing_carbine");
        Files.writeString(path, existing, StandardCharsets.UTF_8);

        AfsConfiguration configuration = loader.load(
                path,
                () -> {
                    throw new AssertionError("The default writer must not replace an existing file");
                }
        );

        assertEquals("existing_carbine", configuration.firearms().getFirst().id().value());
        assertEquals(existing, Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void readsExistingConfigurationWithoutInvokingDefaultWriter(@TempDir Path tempDir)
            throws IOException {
        Path path = tempDir.resolve("config.yml");
        String existing = validConfiguration().replace("training_carbine", "reload_carbine");
        Files.writeString(path, existing, StandardCharsets.UTF_8);

        AfsConfiguration configuration = loader.read(path);

        assertEquals("reload_carbine", configuration.firearms().getFirst().id().value());
        assertEquals(existing, Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void reportsMalformedYamlWithoutConflatingItWithFileIo(@TempDir Path tempDir)
            throws IOException {
        Path path = tempDir.resolve("config.yml");
        Files.writeString(path, "schemaVersion: [unterminated", StandardCharsets.UTF_8);

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> loader.load(path, () -> {
                    throw new AssertionError("The existing malformed file must be read");
                })
        );

        assertEquals(ConfigurationReadFailureKind.MALFORMED_YAML, exception.kind());
    }

    @Test
    void reportsUnsupportedSchemaAsStructuredFailure(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("config.yml");
        Files.writeString(
                path,
                validConfiguration().replace("schemaVersion: '0.1'", "schemaVersion: '0.2'"),
                StandardCharsets.UTF_8
        );

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> loader.load(path, () -> {
                    throw new AssertionError("The existing unsupported-schema file must be read");
                })
        );

        assertEquals(ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA, exception.kind());
        assertEquals("Unsupported AFS schema version: 0.2", exception.getMessage());
    }

    @Test
    void propagatesFileIoFailure(@TempDir Path tempDir) {
        Path path = tempDir.resolve("missing").resolve("config.yml");

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(path, () -> {
                    // Deliberately leave the file absent to verify the store's I/O boundary.
                })
        );

        assertEquals(NoSuchFileException.class, exception.getClass());
        assertFalse(Files.exists(path));
    }

    private static String validConfiguration() {
        return """
                schemaVersion: '0.1'
                firearms:
                  - id: training_carbine
                    fireRatePerSecond: 10.0
                    magazineCapacity: 30
                """;
    }
}
