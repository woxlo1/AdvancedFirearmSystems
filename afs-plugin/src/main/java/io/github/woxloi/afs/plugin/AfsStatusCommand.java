package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Handles the read-only {@code /afs status} command.
 */
public final class AfsStatusCommand implements CommandExecutor {
    public static final String STATUS_PERMISSION = "afs.command.status";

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
        AfsStatusMessages messages = messagesFor(sender);
        if (!sender.hasPermission(STATUS_PERMISSION)) {
            sender.sendMessage(messages.noPermission());
            return true;
        }
        if (args.length != 1 || !"status".equalsIgnoreCase(args[0])) {
            sender.sendMessage(messages.usage());
            return true;
        }

        sender.sendMessage(messages.status(configurationSupplier.get()));
        return true;
    }

    private static AfsStatusMessages messagesFor(CommandSender sender) {
        if (sender instanceof Player player) {
            String locale = player.getLocale();
            if (locale != null && !locale.isBlank()) {
                return new AfsStatusMessages(
                        Locale.forLanguageTag(locale.replace('_', '-'))
                );
            }
        }
        return new AfsStatusMessages(Locale.ENGLISH);
    }
}
