package io.github.woxloi.afs.migration.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public final class MigrationConverterTest {

    @Test
    void convertsSourceDocumentIntoEvidencePreservingReport() {
        MigrationConverter<String> converter = sourceDocument -> new MigrationReport(
                new MigrationSource("ExampleSource", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(new MigrationReportEntry(
                        sourceDocument + ".Weapon.Unknown",
                        "Unknown",
                        "Unknown",
                        MigrationEvidenceStatus.UNKNOWN,
                        MigrationConversionStatus.UNKNOWN,
                        Optional.empty(),
                        "synthetic:test-input",
                        "2026-12-27",
                        "Not defined",
                        MigrationFixtureStatus.SYNTHETIC,
                        "No exact source version is established",
                        "Behavior was not observed"
                )),
                List.of("Resolve the source version before conversion")
        );

        MigrationReport report = converter.convert("source");

        assertEquals("ExampleSource", report.source().pluginId());
        assertEquals("source.Weapon.Unknown", report.entries().getFirst().sourcePath());
        assertEquals(MigrationConversionStatus.UNKNOWN, report.entries().getFirst().conversionStatus());
        assertEquals(
                List.of("Resolve the source version before conversion"),
                report.requiredManualActions()
        );
    }
}
