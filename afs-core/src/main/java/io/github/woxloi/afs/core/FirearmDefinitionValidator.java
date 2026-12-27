package io.github.woxloi.afs.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates the raw input used to create a firearm definition.
 */
public final class FirearmDefinitionValidator {

    private FirearmDefinitionValidator() {
    }

    /**
     * Validates firearm definition input without throwing for field errors.
     *
     * @param id raw firearm identifier
     * @param fireRatePerSecond raw firing rate
     * @param magazineCapacity raw magazine capacity
     * @return ordered validation diagnostics
     */
    public static ConfigurationValidationResult validate(
            String id,
            Double fireRatePerSecond,
            Integer magazineCapacity
    ) {
        List<ConfigurationDiagnostic> diagnostics = new ArrayList<>();

        if (id == null) {
            diagnostics.add(error("id", "id is required"));
        } else if (!id.matches("[a-z0-9_]+")) {
            diagnostics.add(error(
                    "id",
                    "id must use lowercase letters, digits, and underscores"
            ));
        }

        if (fireRatePerSecond == null) {
            diagnostics.add(error("fireRatePerSecond", "fireRatePerSecond is required"));
        } else if (!Double.isFinite(fireRatePerSecond) || fireRatePerSecond <= 0.0) {
            diagnostics.add(error(
                    "fireRatePerSecond",
                    "fireRatePerSecond must be a finite value greater than zero"
            ));
        }

        if (magazineCapacity == null) {
            diagnostics.add(error("magazineCapacity", "magazineCapacity is required"));
        } else if (magazineCapacity <= 0) {
            diagnostics.add(error(
                    "magazineCapacity",
                    "magazineCapacity must be greater than zero"
            ));
        }

        return new ConfigurationValidationResult(diagnostics);
    }

    private static ConfigurationDiagnostic error(String path, String message) {
        return new ConfigurationDiagnostic(DiagnosticSeverity.ERROR, path, message);
    }
}
