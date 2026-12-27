package io.github.woxloi.afs.migration.api;

import java.util.Objects;

/**
 * Immutable identity and version scope for a source plugin.
 *
 * @param pluginId stable source plugin identifier
 * @param versionScope exact version, range, or explicit Unknown value
 */
public record MigrationSource(
        String pluginId,
        String versionScope
) {
    public MigrationSource {
        requireText(pluginId, "pluginId");
        requireText(versionScope, "versionScope");
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
