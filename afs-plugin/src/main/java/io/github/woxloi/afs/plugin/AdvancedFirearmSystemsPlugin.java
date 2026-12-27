package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.platform.paper.PaperPlatformAdapter;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdvancedFirearmSystemsPlugin extends JavaPlugin {

    private PaperPlatformAdapter platformAdapter;

    @Override
    public void onEnable() {
        platformAdapter = new PaperPlatformAdapter(this);
        platformAdapter.enable();
    }
}
