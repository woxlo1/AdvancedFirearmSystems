package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Localized messages for the read-only AFS status command.
 *
 * <p>The English resource bundle is the fallback for unsupported locales.</p>
 */
public final class AfsStatusMessages {
    private final ResourceBundle bundle;

    public AfsStatusMessages(Locale locale) {
        Objects.requireNonNull(locale, "locale");
        bundle = ResourceBundle.getBundle(
                "messages",
                locale,
                AfsStatusMessages.class.getClassLoader()
        );
    }

    public String usage() {
        return bundle.getString("status.usage");
    }

    public String status(AfsConfiguration configuration) {
        return configurationMessage("status.loaded", configuration);
    }

    public String reloadUsage() {
        return bundle.getString("reload.usage");
    }

    public String reloadSuccess(AfsConfiguration configuration) {
        return configurationMessage("reload.success", configuration);
    }

    public String reloadFailure() {
        return bundle.getString("reload.failure");
    }

    public String noPermission() {
        return bundle.getString("status.no_permission");
    }

    private String configurationMessage(String key, AfsConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");
        return MessageFormat.format(
                bundle.getString(key),
                configuration.schemaVersion().value(),
                configuration.firearms().size()
        );
    }
}
