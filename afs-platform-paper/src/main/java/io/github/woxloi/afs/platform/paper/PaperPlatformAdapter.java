package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Boundary object for Paper-specific integration.
 */
public final class PaperPlatformAdapter {

    private final JavaPlugin plugin;
    private volatile AfsConfiguration configuration;

    public PaperPlatformAdapter(JavaPlugin plugin, AfsConfiguration configuration) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
    }

    public AfsConfiguration configuration() {
        return configuration;
    }

    /**
     * Replaces the accepted configuration snapshot without starting gameplay behavior.
     *
     * @param configuration validated configuration snapshot
     */
    public void reloadConfiguration(AfsConfiguration configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        plugin.getLogger().info("Paper platform adapter configuration reloaded.");
    }

    public void enable() {
        plugin.getLogger().info("Paper platform adapter initialized.");
    }
}
