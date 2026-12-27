package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Immutable diagnostic produced while validating configuration input.
 *
 * @param severity diagnostic severity
 * @param path stable field path associated with the diagnostic
 * @param message English diagnostic message
 */
public record ConfigurationDiagnostic(
        DiagnosticSeverity severity,
        String path,
        String message
) {
    public ConfigurationDiagnostic {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(message, "message");
        if (path.isBlank()) {
            throw new IllegalArgumentException("path must not be blank");
        }
        if (message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }
}
