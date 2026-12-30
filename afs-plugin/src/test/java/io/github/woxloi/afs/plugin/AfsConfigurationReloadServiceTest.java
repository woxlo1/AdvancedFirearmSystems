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
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AfsConfigurationReloadServiceTest {

    @Test
    void appliesOnlyAValidatedReplacement(@TempDir Path tempDir) throws IOException {
        Context context = context(tempDir);
        Files.writeString(
                context.path(),
                validConfiguration("reloaded_carbine"),
                StandardCharsets.UTF_8
        );

        AfsConfiguration reloaded = context.service().reload();

        assertEquals("reloaded_carbine", reloaded.firearms().getFirst().id().value());
        assertSame(reloaded, context.coordinator().currentConfiguration());
        assertSame(reloaded, context.applied().get());
    }

    @Test
    void retainsBothSnapshotsAfterMalformedYaml(@TempDir Path tempDir) throws IOException {
        Context context = context(tempDir);
        Files.writeString(
                context.path(),
                "schemaVersion: [unterminated",
                StandardCharsets.UTF_8
        );

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> context.service().reload()
        );

        assertEquals(ConfigurationReadFailureKind.MALFORMED_YAML, exception.kind());
        assertSame(context.initial(), context.coordinator().currentConfiguration());
        assertSame(context.initial(), context.applied().get());
    }

    @Test
    void retainsBothSnapshotsAfterUnsupportedSchema(@TempDir Path tempDir) throws IOException {
        Context context = context(tempDir);
        Files.writeString(
                context.path(),
                validConfiguration("unsupported_carbine")
                        .replace("schemaVersion: '0.1'", "schemaVersion: '0.2'"),
                StandardCharsets.UTF_8
        );

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> context.service().reload()
        );

        assertEquals(ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA, exception.kind());
        assertSame(context.initial(), context.coordinator().currentConfiguration());
        assertSame(context.initial(), context.applied().get());
    }

    @Test
    void retainsBothSnapshotsAfterMissingFile(@TempDir Path tempDir) throws IOException {
        Context context = context(tempDir);
        Files.delete(context.path());

        NoSuchFileException exception = assertThrows(
                NoSuchFileException.class,
                () -> context.service().reload()
        );

        assertTrue(exception.getMessage().contains("config.yml"));
        assertSame(context.initial(), context.coordinator().currentConfiguration());
        assertSame(context.initial(), context.applied().get());
    }

    @Test
    void retainsBothSnapshotsAfterFileIoFailure(@TempDir Path tempDir) throws IOException {
        Context context = context(tempDir);
        Files.delete(context.path());
        Files.createDirectory(context.path());

        assertThrows(IOException.class, () -> context.service().reload());

        assertSame(context.initial(), context.coordinator().currentConfiguration());
        assertSame(context.initial(), context.applied().get());
        assertTrue(Files.isDirectory(context.path()));
    }

    private static Context context(Path tempDir) throws IOException {
        Path path = tempDir.resolve("config.yml");
        Files.writeString(path, validConfiguration("initial_carbine"), StandardCharsets.UTF_8);
        AfsConfigurationCoordinator coordinator = new AfsConfigurationCoordinator(
                path,
                () -> {
                    throw new AssertionError("The existing configuration must be read");
                }
        );
        AfsConfiguration initial = coordinator.loadInitial();
        AtomicReference<AfsConfiguration> applied = new AtomicReference<>(initial);
        AfsConfigurationReloadService service = new AfsConfigurationReloadService(
                coordinator,
                applied::set
        );
        return new Context(path, coordinator, service, initial, applied);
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

    private record Context(
            Path path,
            AfsConfigurationCoordinator coordinator,
            AfsConfigurationReloadService service,
            AfsConfiguration initial,
            AtomicReference<AfsConfiguration> applied
    ) {
    }
}
