package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.platform.paper.PaperFirearmInteractionListener;
import io.github.woxloi.afs.platform.paper.PaperPlatformAdapter;
import java.io.IOException;
import java.nio.file.Path;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdvancedFirearmSystemsPlugin extends JavaPlugin {

    private PaperPlatformAdapter platformAdapter;
    private AfsConfigurationCoordinator configurationCoordinator;

    @Override
    public void onEnable() {
        Path configurationPath = getDataFolder().toPath().resolve("config.yml");
        try {
            configurationCoordinator = new AfsConfigurationCoordinator(
                    configurationPath,
                    () -> saveResource("config.yml", false)
            );
            AfsConfiguration configuration = configurationCoordinator.loadInitial();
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
        platformAdapter = new PaperPlatformAdapter(
                this,
                configurationCoordinator.currentConfiguration()
        );
        AfsConfigurationReloadService reloadService = new AfsConfigurationReloadService(
                configurationCoordinator,
                platformAdapter::reloadConfiguration
        );
        statusCommand.setExecutor(
                new AfsStatusCommand(
                        configurationCoordinator::currentConfiguration,
                        reloadService::reload
                )
        );
        getServer().getPluginManager().registerEvents(
                new PaperFirearmInteractionListener(
                        platformAdapter.actionBridge(),
                        () -> Math.max(0L, System.nanoTime())
                ),
                this
        );
        getServer().getPluginManager().registerEvents(
                platformAdapter.playerLifecycleListener(),
                this
        );
        platformAdapter.enable();
    }
}
