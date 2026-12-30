package io.github.woxloi.afs.plugin;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.util.Objects;

/**
 * English baseline messages for the read-only AFS status command.
 */
public final class AfsStatusMessages {
    private AfsStatusMessages() {
    }

    public static String usage() {
        return "Usage: /afs status";
    }

    public static String status(AfsConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");
        return "AFS configuration loaded: schema "
                + configuration.schemaVersion().value()
                + ", firearms: "
                + configuration.firearms().size()
                + ".";
    }
}
