package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Handles the AFS status and configuration reload commands.
 */
public final class AfsStatusCommand implements CommandExecutor {
    public static final String STATUS_PERMISSION = "afs.command.status";
    public static final String RELOAD_PERMISSION = "afs.command.reload";

    private final Supplier<AfsConfiguration> configurationSupplier;
    private final ConfigurationReloader configurationReloader;

    public AfsStatusCommand(Supplier<AfsConfiguration> configurationSupplier) {
        this(
                configurationSupplier,
                () -> {
                    throw new UnsupportedOperationException(
                            "Configuration reload is not configured"
                    );
                }
        );
    }

    public AfsStatusCommand(
            Supplier<AfsConfiguration> configurationSupplier,
            ConfigurationReloader configurationReloader
    ) {
        this.configurationSupplier = Objects.requireNonNull(
                configurationSupplier,
                "configurationSupplier"
        );
        this.configurationReloader = Objects.requireNonNull(
                configurationReloader,
                "configurationReloader"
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
        if (args.length == 1 && "reload".equalsIgnoreCase(args[0])) {
            return reload(sender, messages);
        }
        if (args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            if (!sender.hasPermission(RELOAD_PERMISSION)) {
                sender.sendMessage(messages.noPermission());
                return true;
            }
            sender.sendMessage(messages.reloadUsage());
            return true;
        }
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

    private boolean reload(CommandSender sender, AfsStatusMessages messages) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            sender.sendMessage(messages.noPermission());
            return true;
        }
        try {
            sender.sendMessage(messages.reloadSuccess(configurationReloader.reload()));
        } catch (IOException | RuntimeException exception) {
            sender.sendMessage(messages.reloadFailure());
        }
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

    @FunctionalInterface
    public interface ConfigurationReloader {
        AfsConfiguration reload() throws IOException;
    }
}
