package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.platform.paper.PaperPlatformAdapter;
import java.io.IOException;
import java.nio.file.Path;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdvancedFirearmSystemsPlugin extends JavaPlugin {

    private PaperPlatformAdapter platformAdapter;
    private AfsConfiguration configuration;

    @Override
    public void onEnable() {
        Path configurationPath = getDataFolder().toPath().resolve("config.yml");
        try {
            configuration = new AfsPluginConfigurationLoader().load(
                    configurationPath,
                    () -> saveResource("config.yml", false)
            );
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

        PluginCommand statusCommand = getCommand("afs");
        if (statusCommand == null) {
            getLogger().severe("The afs command is missing from plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        statusCommand.setExecutor(new AfsStatusCommand(() -> configuration));

        platformAdapter = new PaperPlatformAdapter(this, configuration);
        platformAdapter.enable();
    }
}
