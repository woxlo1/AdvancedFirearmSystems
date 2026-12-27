package io.github.woxloi.afs.storage;

import java.util.Objects;

/**
 * Reports why an AFS YAML configuration document could not be read.
 */
public final class ConfigurationReadException extends RuntimeException {
    private final ConfigurationReadFailureKind kind;

    public ConfigurationReadException(ConfigurationReadFailureKind kind, String message) {
        super(message);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public ConfigurationReadException(
            ConfigurationReadFailureKind kind,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public ConfigurationReadFailureKind kind() {
        return kind;
    }
}
