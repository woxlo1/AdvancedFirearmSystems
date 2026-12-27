package io.github.woxloi.afs.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

public final class FirearmDefinitionValidatorTest {

    @Test
    void acceptsValidInput() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate("carbine", 10.0, 30);

        assertTrue(result.isValid());
        assertTrue(result.diagnostics().isEmpty());
    }

    @Test
    void reportsMissingIdentifier() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate(null, 10.0, 30);

        assertInvalidDiagnostic(result, "id", "id is required");
    }

    @Test
    void reportsInvalidIdentifier() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate("Carbine", 10.0, 30);

        assertInvalidDiagnostic(
                result,
                "id",
                "id must use lowercase letters, digits, and underscores"
        );
    }

    @Test
    void reportsInvalidFireRate() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate("carbine", 0.0, 30);

        assertInvalidDiagnostic(
                result,
                "fireRatePerSecond",
                "fireRatePerSecond must be a finite value greater than zero"
        );
    }

    @Test
    void reportsInvalidMagazineCapacity() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate("carbine", 10.0, 0);

        assertInvalidDiagnostic(
                result,
                "magazineCapacity",
                "magazineCapacity must be greater than zero"
        );
    }

    @Test
    void reportsNullValuesInStableFieldOrder() {
        ConfigurationValidationResult result =
                FirearmDefinitionValidator.validate(null, null, null);

        assertFalse(result.isValid());
        assertIterableEquals(
                List.of("id", "fireRatePerSecond", "magazineCapacity"),
                result.diagnostics().stream().map(ConfigurationDiagnostic::path).toList()
        );
    }

    @Test
    void preservesDiagnosticSeverityPathAndMessage() {
        ConfigurationDiagnostic diagnostic = new ConfigurationDiagnostic(
                DiagnosticSeverity.WARNING,
                "fireRatePerSecond",
                "value is unusually high"
        );

        assertEquals(DiagnosticSeverity.WARNING, diagnostic.severity());
        assertEquals("fireRatePerSecond", diagnostic.path());
        assertEquals("value is unusually high", diagnostic.message());
    }

    @Test
    void treatsWarningsAsValidButErrorsAsInvalid() {
        ConfigurationDiagnostic firstWarning = new ConfigurationDiagnostic(
                DiagnosticSeverity.WARNING,
                "fireRatePerSecond",
                "value is unusually high"
        );
        ConfigurationDiagnostic secondWarning = new ConfigurationDiagnostic(
                DiagnosticSeverity.WARNING,
                "magazineCapacity",
                "capacity is unusually low"
        );
        ConfigurationDiagnostic error = new ConfigurationDiagnostic(
                DiagnosticSeverity.ERROR,
                "id",
                "id is required"
        );

        ConfigurationValidationResult singleWarning =
                new ConfigurationValidationResult(List.of(firstWarning));
        assertTrue(singleWarning.isValid());
        assertIterableEquals(List.of(firstWarning), singleWarning.diagnostics());

        ConfigurationValidationResult warningOnly =
                new ConfigurationValidationResult(List.of(firstWarning, secondWarning));
        assertTrue(warningOnly.isValid());
        assertIterableEquals(
                List.of(firstWarning, secondWarning),
                warningOnly.diagnostics()
        );

        ConfigurationValidationResult mixed =
                new ConfigurationValidationResult(List.of(firstWarning, error, secondWarning));
        assertFalse(mixed.isValid());
        assertIterableEquals(
                List.of(firstWarning, error, secondWarning),
                mixed.diagnostics()
        );
    }

    @Test
    void copiesDiagnosticList() {
        List<ConfigurationDiagnostic> diagnostics = new java.util.ArrayList<>();
        diagnostics.add(new ConfigurationDiagnostic(
                DiagnosticSeverity.ERROR,
                "id",
                "id is required"
        ));

        ConfigurationValidationResult result = new ConfigurationValidationResult(diagnostics);
        diagnostics.clear();

        assertEquals(1, result.diagnostics().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> result.diagnostics().add(new ConfigurationDiagnostic(
                        DiagnosticSeverity.ERROR,
                        "id",
                        "id is required"
                ))
        );
    }

    private static void assertInvalidDiagnostic(
            ConfigurationValidationResult result,
            String expectedPath,
            String expectedMessage
    ) {
        assertFalse(result.isValid());
        assertEquals(1, result.diagnostics().size());
        ConfigurationDiagnostic diagnostic = result.diagnostics().getFirst();
        assertEquals(DiagnosticSeverity.ERROR, diagnostic.severity());
        assertEquals(expectedPath, diagnostic.path());
        assertEquals(expectedMessage, diagnostic.message());
    }
}
