package io.github.woxloi.afs.migration.api;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable identity and version scope for a source plugin.
 *
 * @param pluginId stable source plugin identifier
 * @param versionScope exact version, explicit range, or Unknown; non-version placeholders are rejected
 */
public record MigrationSource(
        String pluginId,
        String versionScope
) {
    private static final Set<String> NON_VERSION_PLACEHOLDERS = Set.of(
            "latest",
            "current",
            "tbd",
            "pending",
            "n/a"
    );

    public MigrationSource {
        requireText(pluginId, "pluginId");
        requireText(versionScope, "versionScope");
        validateVersionScope(versionScope);
    }

    /**
     * Returns whether the source version scope is explicit rather than the
     * research-only Unknown sentinel.
     *
     * @return true when the version scope can identify a concrete version or range
     */
    public boolean hasExplicitVersionScope() {
        return !"unknown".equalsIgnoreCase(versionScope.trim());
    }

    private static void validateVersionScope(String value) {
        if (!value.equals(value.trim())) {
            throw new IllegalArgumentException(
                    "versionScope must not have leading or trailing whitespace"
            );
        }
        if (NON_VERSION_PLACEHOLDERS.contains(value.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException(
                    "versionScope must be an exact version, explicit range, or Unknown"
            );
        }
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
