package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Boundary object for Paper-specific integration.
 */
public final class PaperPlatformAdapter {

    private final JavaPlugin plugin;
    private final PerPlayerFirearmStateService playerStateService;
    private final PaperFirearmActionBridge actionBridge;
    private volatile AfsConfiguration configuration;

    public PaperPlatformAdapter(JavaPlugin plugin, AfsConfiguration configuration) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.playerStateService = new PerPlayerFirearmStateService(configuration);
        this.actionBridge = new PaperFirearmActionBridge(
                playerStateService,
                new PaperFirearmItemIdentity(plugin)
        );
    }

    public AfsConfiguration configuration() {
        return configuration;
    }

    /**
     * Returns the bridge used by the Paper event boundary.
     *
     * @return tagged-item action bridge
     */
    public PaperFirearmActionBridge actionBridge() {
        return actionBridge;
    }

    /**
     * Creates the lifecycle listener backed by this adapter's state service.
     *
     * @return player lifecycle listener
     */
    public PaperFirearmPlayerLifecycleListener playerLifecycleListener() {
        return new PaperFirearmPlayerLifecycleListener(playerStateService);
    }

    /**
     * Replaces the accepted configuration snapshot and resets in-memory player state.
     *
     * @param configuration validated configuration snapshot
     */
    public void reloadConfiguration(AfsConfiguration configuration) {
        AfsConfiguration replacement = Objects.requireNonNull(configuration, "configuration");
        this.configuration = replacement;
        playerStateService.replaceConfiguration(replacement);
        plugin.getLogger().info("Paper platform adapter configuration reloaded.");
    }

    public void enable() {
        plugin.getLogger().info("Paper platform adapter initialized.");
    }
}
