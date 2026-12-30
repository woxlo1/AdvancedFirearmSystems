package io.github.woxloi.afs.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AfsConfigurationFileStoreTest {
    private final AfsConfigurationFileStore store = new AfsConfigurationFileStore();
    private final AfsConfigurationYamlCodec codec = new AfsConfigurationYamlCodec();

    @Test
    void roundTripPreservesValuesAndOrder(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("afs.yml");
        AfsConfiguration source = configuration();

        store.write(path, source);

        assertEquals(source, store.read(path));
        assertEquals(
                codec.write(source),
                Files.readString(path, StandardCharsets.UTF_8)
        );
    }

    @Test
    void replacesExistingFileInsteadOfAppending(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("afs.yml");
        Files.writeString(path, "stale content that must disappear", StandardCharsets.UTF_8);

        AfsConfiguration source = configuration();
        store.write(path, source);

        assertEquals(codec.write(source), Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void reportsMissingFileAsIoFailure(@TempDir Path tempDir) {
        Path path = tempDir.resolve("missing.yml");

        IOException exception = assertThrows(IOException.class, () -> store.read(path));

        assertEquals(NoSuchFileException.class, exception.getClass());
    }

    @Test
    void preservesInvalidYamlFailureKind(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("invalid.yml");
        Files.writeString(path, "schemaVersion: [unterminated", StandardCharsets.UTF_8);

        ConfigurationReadException exception = assertThrows(
                ConfigurationReadException.class,
                () -> store.read(path)
        );

        assertEquals(ConfigurationReadFailureKind.MALFORMED_YAML, exception.kind());
    }

    @Test
    void validatesBeforeModifyingExistingFile(@TempDir Path tempDir) throws IOException {
        Path path = tempDir.resolve("afs.yml");
        Files.writeString(path, "existing content", StandardCharsets.UTF_8);
        AfsConfiguration unsupported = new AfsConfiguration(
                new AfsSchemaVersion("0.2"),
                List.of(firearm("carbine", 10.0, 30))
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> store.write(path, unsupported)
        );

        assertEquals("Unsupported AFS schema version: 0.2", exception.getMessage());
        assertEquals("existing content", Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void doesNotCreateParentDirectories(@TempDir Path tempDir) {
        Path parent = tempDir.resolve("nested");
        Path path = parent.resolve("afs.yml");

        assertThrows(IOException.class, () -> store.write(path, configuration()));

        org.junit.jupiter.api.Assertions.assertFalse(Files.exists(parent));
    }

    private static AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        firearm("carbine", 10.0, 30),
                        firearm("pistol", 3.5, 12)
                )
        );
    }

    private static FirearmDefinition firearm(String id, double fireRate, int capacity) {
        return new FirearmDefinition(new FirearmId(id), fireRate, capacity);
    }
}
