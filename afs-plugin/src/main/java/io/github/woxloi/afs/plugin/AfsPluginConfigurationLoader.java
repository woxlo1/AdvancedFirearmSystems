package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.storage.AfsConfigurationFileStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Loads the one startup configuration file without depending on the Paper runtime.
 */
public final class AfsPluginConfigurationLoader {
    private final AfsConfigurationFileStore fileStore;

    /**
     * Creates a loader backed by the standard AFS configuration file store.
     */
    public AfsPluginConfigurationLoader() {
        this(new AfsConfigurationFileStore());
    }

    AfsPluginConfigurationLoader(AfsConfigurationFileStore fileStore) {
        this.fileStore = Objects.requireNonNull(fileStore, "fileStore");
    }

    /**
     * Reads and validates an existing configuration file without creating a default.
     *
     * @param path configuration file path
     * @return validated configuration
     * @throws IOException when the file cannot be read
     */
    public AfsConfiguration read(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        return fileStore.read(path);
    }

    /**
     * Creates a default configuration file when absent, then reads and validates it.
     *
     * @param path configuration file path
     * @param defaultConfigurationWriter callback that writes the packaged default
     * @return validated configuration
     * @throws IOException when default creation or file reading fails
     */
    public AfsConfiguration load(
            Path path,
            DefaultConfigurationWriter defaultConfigurationWriter
    ) throws IOException {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(defaultConfigurationWriter, "defaultConfigurationWriter");

        if (Files.notExists(path)) {
            defaultConfigurationWriter.write();
        }
        return fileStore.read(path);
    }

    @FunctionalInterface
    public interface DefaultConfigurationWriter {
        void write() throws IOException;
    }
}
