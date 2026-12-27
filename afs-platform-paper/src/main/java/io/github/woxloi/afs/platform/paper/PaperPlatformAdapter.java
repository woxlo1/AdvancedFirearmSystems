package io.github.woxloi.afs.platform.paper;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Boundary object for Paper-specific integration.
 */
public final class PaperPlatformAdapter {

    private final JavaPlugin plugin;

    public PaperPlatformAdapter(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void enable() {
        plugin.getLogger().info("Paper platform adapter initialized.");
    }
}
