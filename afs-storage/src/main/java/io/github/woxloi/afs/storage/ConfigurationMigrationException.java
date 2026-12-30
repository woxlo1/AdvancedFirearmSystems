package io.github.woxloi.afs.storage;

import java.util.Objects;

/**
 * Reports a failure in the explicitly registered AFS schema migration graph.
 */
public final class ConfigurationMigrationException extends RuntimeException {
    private final ConfigurationMigrationFailureKind kind;

    public ConfigurationMigrationException(
            ConfigurationMigrationFailureKind kind,
            String message
    ) {
        super(message);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public ConfigurationMigrationException(
            ConfigurationMigrationFailureKind kind,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public ConfigurationMigrationFailureKind kind() {
        return kind;
    }
}
