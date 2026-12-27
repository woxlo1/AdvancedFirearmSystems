package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Immutable version identifier for the AFS configuration schema.
 *
 * @param value nonblank schema version
 */
public record AfsSchemaVersion(String value) {
    public AfsSchemaVersion {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("value must not be blank");
        }
    }
}
