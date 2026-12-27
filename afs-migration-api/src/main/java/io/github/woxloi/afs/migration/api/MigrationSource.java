package io.github.woxloi.afs.migration.api;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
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
    private static final Pattern EXPLICIT_VERSION_SCOPE_PATTERN = Pattern.compile(
            "\\\\d+(?:\\\\.\\\\d+)*(?:\\\\.x)?(?:-\\\\d+(?:\\\\.\\\\d+)*(?:\\\\.x)?)?",
            Pattern.CASE_INSENSITIVE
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
        return EXPLICIT_VERSION_SCOPE_PATTERN.matcher(versionScope).matches();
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
        if (!"unknown".equalsIgnoreCase(value)
                && !EXPLICIT_VERSION_SCOPE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "versionScope must be an exact numeric version, an explicit numeric range, or Unknown"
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
