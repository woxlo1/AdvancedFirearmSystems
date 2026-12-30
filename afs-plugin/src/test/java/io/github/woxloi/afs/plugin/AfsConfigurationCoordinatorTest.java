package io.github.woxloi.afs.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AfsConfigurationCoordinatorTest {

    @Test
    void rejectsNullConstructorInputs(@TempDir Path tempDir) {
        assertThrows(
                NullPointerException.class,
                () -> new AfsConfigurationCoordinator(null, () -> {
                })
        );
        assertThrows(
                NullPointerException.class,
                () -> new AfsConfigurationCoordinator(tempDir.resolve("config.yml"), null)
        );
    }

    @Test
    void requiresAnInitialSnapshotBeforeItCanBeRead(@TempDir Path tempDir) {
        AfsConfigurationCoordinator coordinator = coordinator(tempDir);

        assertThrows(IllegalStateException.class, coordinator::currentConfiguration);
    }

    @Test
    void loadsInitialSnapshotAndReplacesItOnlyAfterSuccessfulReload(
            @TempDir Path tempDir
    ) throws IOException {
        Path path = tempDir.resolve("config.yml");
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> Files.writeString(path, validConfiguration("initial_carbine"))
        );

        AfsConfiguration initial = coordinator.loadInitial();
        Files.writeString(path, validConfiguration("reloaded_carbine"));

        AfsConfiguration reloaded = coordinator.reload();

        assertEquals("initial_carbine", initial.firearms().getFirst().id().value());
        assertEquals("reloaded_carbine", reloaded.firearms().getFirst().id().value());
        assertSame(reloaded, coordinator.currentConfiguration());
    }

    @Test
    void doesNotCreateMissingFileDuringReloadAndRetainsPreviousSnapshot(
            @TempDir Path tempDir
    ) throws IOException {
        Path path = tempDir.resolve("config.yml");
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> Files.writeString(path, validConfiguration("initial_carbine"))
        );
        AfsConfiguration initial = coordinator.loadInitial();
        Files.delete(path);

        NoSuchFileException exception = assertThrows(
                NoSuchFileException.class,
                coordinator::reload
        );

        assertTrue(exception.getMessage().contains("config.yml"));
        assertSame(initial, coordinator.currentConfiguration());
        assertTrue(Files.notExists(path));
    }

    @Test
    void retainsPreviousSnapshotWhenReloadHitsFileIoFailure(@TempDir Path tempDir)
            throws IOException {
        Path path = tempDir.resolve("config.yml");
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> Files.writeString(path, validConfiguration("initial_carbine"))
        );
        AfsConfiguration initial = coordinator.loadInitial();
        Files.delete(path);
        Files.createDirectory(path);

        assertThrows(IOException.class, coordinator::reload);

        assertSame(initial, coordinator.currentConfiguration());
        assertTrue(Files.isDirectory(path));
    }

    @Test
    void retainsPreviousSnapshotWhenReloadedYamlIsMalformed(@TempDir Path tempDir)
            throws IOException {
        Path path = tempDir.resolve("config.yml");
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> Files.writeString(path, validConfiguration("initial_carbine"))
        );
        AfsConfiguration initial = coordinator.loadInitial();
        Files.writeString(path, "schemaVersion: [unterminated", StandardCharsets.UTF_8);

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                coordinator::reload
        );

        assertEquals(ConfigurationReadFailureKind.MALFORMED_YAML, exception.kind());
        assertSame(initial, coordinator.currentConfiguration());
    }

    @Test
    void retainsPreviousSnapshotWhenReloadedSchemaIsUnsupported(@TempDir Path tempDir)
            throws IOException {
        Path path = tempDir.resolve("config.yml");
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> Files.writeString(path, validConfiguration("initial_carbine"))
        );
        AfsConfiguration initial = coordinator.loadInitial();
        Files.writeString(
                path,
                validConfiguration("unsupported_carbine")
                        .replace("schemaVersion: '0.1'", "schemaVersion: '0.2'"),
                StandardCharsets.UTF_8
        );

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                coordinator::reload
        );

        assertEquals(ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA, exception.kind());
        assertSame(initial, coordinator.currentConfiguration());
    }

    private static AfsConfigurationCoordinator coordinator(@TempDir Path tempDir) {
        return new AfsConfigurationCoordinator(
                tempDir.resolve("config.yml"),
                () -> {
                }
        );
    }

    private static String validConfiguration(String firearmId) {
        return """
                schemaVersion: '0.1'
                firearms:
                  - id: %s
                    fireRatePerSecond: 10.0
                    magazineCapacity: 30
                """.formatted(firearmId);
    }
}
