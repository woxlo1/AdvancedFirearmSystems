package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.platform.paper.PaperPlatformAdapter;
import io.github.woxloi.afs.storage.AfsConfigurationFileStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdvancedFirearmSystemsPlugin extends JavaPlugin {

    private PaperPlatformAdapter platformAdapter;
    private AfsConfiguration configuration;

    @Override
    public void onEnable() {
        Path configurationPath = getDataFolder().toPath().resolve("config.yml");
        try {
            if (!Files.exists(configurationPath)) {
                saveResource("config.yml", false);
            }
            configuration = new AfsConfigurationFileStore().read(configurationPath);
        } catch (IOException | RuntimeException exception) {
            getLogger().severe(
                    "Failed to load AFS configuration from "
                            + configurationPath
                            + ": "
                            + exception.getMessage()
            );
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        platformAdapter = new PaperPlatformAdapter(this);
        platformAdapter.enable();
    }
}
