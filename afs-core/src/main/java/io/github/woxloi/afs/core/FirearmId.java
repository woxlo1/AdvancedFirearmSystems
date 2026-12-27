package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Stable identifier for an AFS firearm definition.
 */
public record FirearmId(String value) {

    public FirearmId {
        Objects.requireNonNull(value, "value");
        if (!value.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Firearm IDs must use lowercase letters, digits, and underscores");
        }
    }
}
