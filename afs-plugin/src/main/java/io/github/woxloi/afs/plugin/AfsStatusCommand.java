package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.util.Objects;
import java.util.function.Supplier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * Handles the read-only {@code /afs status} command.
 */
public final class AfsStatusCommand implements CommandExecutor {
    private final Supplier<AfsConfiguration> configurationSupplier;

    public AfsStatusCommand(Supplier<AfsConfiguration> configurationSupplier) {
        this.configurationSupplier = Objects.requireNonNull(
                configurationSupplier,
                "configurationSupplier"
        );
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (args.length != 1 || !"status".equalsIgnoreCase(args[0])) {
            sender.sendMessage(AfsStatusMessages.usage());
            return true;
        }

        sender.sendMessage(AfsStatusMessages.status(configurationSupplier.get()));
        return true;
    }
}
