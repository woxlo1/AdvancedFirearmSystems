package io.github.woxloi.afs.migration.crackshot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.migration.api.MigrationConversionStatus;
import io.github.woxloi.afs.migration.api.MigrationConverter;
import io.github.woxloi.afs.migration.api.MigrationEvidenceStatus;
import io.github.woxloi.afs.migration.api.MigrationFixtureStatus;
import io.github.woxloi.afs.migration.api.MigrationReport;
import io.github.woxloi.afs.migration.api.MigrationReportEntry;
import java.util.List;
import org.junit.jupiter.api.Test;

public final class CrackShotInventoryReportGeneratorTest {
    private final CrackShotDocumentParser parser = new CrackShotDocumentParser();
    private final MigrationConverter<CrackShotDocument> converter =
            new CrackShotInventoryReportGenerator("0.1.0-test", "0.1", "2026-12-27");

    @Test
    void emitsDeterministicLeafPathsAndPreservesUnknownStatus() {
        MigrationReport report = converter.convert(parser.parse("""
                Carbine:
                  Item_Information:
                    Item_Type: 258
                  Shooting:
                    Projectile_Type: snowball
                    Projectile_Damage: 5
                  Tags: [experimental, unknown]
                """));

        assertEquals(List.of(
                "Carbine.Item_Information.Item_Type",
                "Carbine.Shooting.Projectile_Type",
                "Carbine.Shooting.Projectile_Damage",
                "Carbine.Tags[0]",
                "Carbine.Tags[1]"
        ), report.entries().stream().map(MigrationReportEntry::sourcePath).toList());
        assertTrue(report.entries().stream().allMatch(entry ->
                entry.evidenceStatus() == MigrationEvidenceStatus.UNKNOWN
                        && entry.conversionStatus() == MigrationConversionStatus.UNKNOWN
                        && entry.afsPath().isEmpty()
                        && entry.fixtureStatus() == MigrationFixtureStatus.MISSING
        ));
        assertFalse(report.isFullyConverted());
        assertEquals(1, report.requiredManualActions().size());
    }

    @Test
    void retainsEmptyContainersAsInventoryEntries() {
        MigrationReport report = converter.convert(parser.parse("""
                Carbine:
                  Shooting: {}
                  Tags: []
                """));

        assertEquals(List.of(
                "Carbine.Shooting",
                "Carbine.Tags"
        ), report.entries().stream().map(MigrationReportEntry::sourcePath).toList());
        assertEquals("mapping (empty)", report.entries().getFirst().typeAndValues());
        assertEquals("list (empty)", report.entries().get(1).typeAndValues());
    }

    @Test
    void supportsEmptyDocumentsWithoutClaimingConversion() {
        MigrationReport report = converter.convert(parser.parse("{}"));

        assertTrue(report.entries().isEmpty());
        assertFalse(report.isFullyConverted());
        assertEquals("Unknown", report.source().versionScope());
    }
}
