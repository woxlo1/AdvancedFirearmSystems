package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Applies a successfully reloaded configuration to the next platform boundary.
 *
 * <p>The coordinator validates and replaces its snapshot before the applier is called.
 * This service does not start a Paper server or implement gameplay behavior.</p>
 */
public final class AfsConfigurationReloadService {
    private final AfsConfigurationCoordinator coordinator;
    private final Consumer<AfsConfiguration> applier;

    public AfsConfigurationReloadService(
            AfsConfigurationCoordinator coordinator,
            Consumer<AfsConfiguration> applier
    ) {
        this.coordinator = Objects.requireNonNull(coordinator, "coordinator");
        this.applier = Objects.requireNonNull(applier, "applier");
    }

    /**
     * Reloads the existing file and applies the new snapshot only after validation succeeds.
     *
     * @return the validated replacement configuration
     * @throws IOException when the existing file cannot be read
     * @throws RuntimeException when the configuration is malformed or unsupported
     */
    public AfsConfiguration reload() throws IOException {
        AfsConfiguration reloaded = coordinator.reload();
        applier.accept(reloaded);
        return reloaded;
    }
}
