package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Owns the currently accepted immutable AFS configuration snapshot.
 *
 * <p>This coordinator is Paper-independent. It does not reload a server,
 * platform adapter, or gameplay state.</p>
 */
public final class AfsConfigurationCoordinator {
    private final AfsPluginConfigurationLoader loader;
    private final Path path;
    private final AfsPluginConfigurationLoader.DefaultConfigurationWriter
            defaultConfigurationWriter;
    private volatile AfsConfiguration currentConfiguration;

    /**
     * Creates a coordinator backed by the standard configuration loader.
     *
     * @param path configuration file path
     * @param defaultConfigurationWriter callback that writes the packaged default
     */
    public AfsConfigurationCoordinator(
            Path path,
            AfsPluginConfigurationLoader.DefaultConfigurationWriter defaultConfigurationWriter
    ) {
        this(path, defaultConfigurationWriter, new AfsPluginConfigurationLoader());
    }

    AfsConfigurationCoordinator(
            Path path,
            AfsPluginConfigurationLoader.DefaultConfigurationWriter defaultConfigurationWriter,
            AfsPluginConfigurationLoader loader
    ) {
        this.path = Objects.requireNonNull(path, "path");
        this.defaultConfigurationWriter = Objects.requireNonNull(
                defaultConfigurationWriter,
                "defaultConfigurationWriter"
        );
        this.loader = Objects.requireNonNull(loader, "loader");
    }

    /**
     * Creates the initial snapshot, writing the packaged default when the file is absent.
     *
     * @return the validated initial configuration
     * @throws IOException when the default cannot be written or the file cannot be read
     */
    public AfsConfiguration loadInitial() throws IOException {
        return replace(loader.load(path, defaultConfigurationWriter));
    }

    /**
     * Reads and validates the existing file, replacing the snapshot only after success.
     *
     * @return the validated replacement configuration
     * @throws IOException when the file cannot be read
     */
    public AfsConfiguration reload() throws IOException {
        return replace(loader.read(path));
    }

    /**
     * Returns the last successfully loaded configuration.
     *
     * @return the current immutable configuration snapshot
     * @throws IllegalStateException when no configuration has been loaded
     */
    public AfsConfiguration currentConfiguration() {
        AfsConfiguration current = currentConfiguration;
        if (current == null) {
            throw new IllegalStateException("AFS configuration has not been loaded");
        }
        return current;
    }

    private AfsConfiguration replace(AfsConfiguration configuration) {
        currentConfiguration = Objects.requireNonNull(configuration, "configuration");
        return currentConfiguration;
    }
}
