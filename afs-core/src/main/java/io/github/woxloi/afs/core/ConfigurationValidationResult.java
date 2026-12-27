package io.github.woxloi.afs.core;

import java.util.List;
import java.util.Objects;

/**
 * Immutable result of validating configuration input.
 *
 * @param diagnostics diagnostics in deterministic validation order
 */
public record ConfigurationValidationResult(
        List<ConfigurationDiagnostic> diagnostics
) {
    public ConfigurationValidationResult {
        Objects.requireNonNull(diagnostics, "diagnostics");
        diagnostics = List.copyOf(diagnostics);
    }

    /**
     * Returns whether no error diagnostics were produced.
     *
     * @return true when the input is valid
     */
    public boolean isValid() {
        return diagnostics.stream()
                .noneMatch(diagnostic -> diagnostic.severity() == DiagnosticSeverity.ERROR);
    }
}
