package io.github.woxloi.afs.migration.api;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public final class MigrationReportTest {

    @Test
    void preservesOrderedEntriesAndMetadata() {
        MigrationReportEntry first = entry(
                "Info.Item_Type",
                MigrationConversionStatus.DIRECT
        );
        MigrationReportEntry second = entry(
                "Shoot.Projectile_Speed",
                MigrationConversionStatus.TRANSFORMED
        );

        MigrationReport report = new MigrationReport(
                new MigrationSource("WeaponMechanics", "4.x"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(first, second),
                List.of()
        );

        assertEquals("WeaponMechanics", report.source().pluginId());
        assertEquals(List.of(first, second), report.entries());
        assertTrue(report.isFullyConverted());
    }

    @Test
    void treatsDirectAndTransformedEntriesAsFullyConverted() {
        for (MigrationConversionStatus status : new MigrationConversionStatus[]{
                MigrationConversionStatus.DIRECT,
                MigrationConversionStatus.TRANSFORMED
        }) {
            MigrationReport report = new MigrationReport(
                    new MigrationSource("CrackShot", "0.98"),
                    "0.1.0-alpha.1",
                    "0.1",
                    List.of(entry("Weapon." + status, status)),
                    List.of()
            );

            assertTrue(report.isFullyConverted(), "Expected complete status: " + status);
        }
    }

    @Test
    void doesNotTreatUnknownVersionAsFullyConverted() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("WeaponMechanics", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry("Info.Item_Type", MigrationConversionStatus.DIRECT),
                        entry("Shoot.Projectile_Speed", MigrationConversionStatus.TRANSFORMED)
                ),
                List.of()
        );

        assertFalse(report.isFullyConverted());
        assertFalse(report.source().hasExplicitVersionScope());
    }

    @Test
    void recognizesExplicitVersionScope() {
        assertTrue(new MigrationSource("WeaponMechanics", "4.3.1").hasExplicitVersionScope());
        assertTrue(new MigrationSource("CrackShot", "0.98").hasExplicitVersionScope());
        assertTrue(new MigrationSource("CrackShot", "0.98.x").hasExplicitVersionScope());
        assertTrue(new MigrationSource("CrackShot", "4.x").hasExplicitVersionScope());
        assertTrue(new MigrationSource("CrackShot", "1.20-1.21").hasExplicitVersionScope());
        assertFalse(new MigrationSource("CrackShot", "Unknown").hasExplicitVersionScope());
        assertFalse(new MigrationSource("CrackShot", "UNKNOWN").hasExplicitVersionScope());
    }

    @Test
    void rejectsNonVersionPlaceholders() {
        for (String versionScope : List.of(
                "latest",
                "LATEST",
                " current ",
                "TBD",
                "pending",
                "N/A",
                "n/a"
        )) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MigrationSource("CrackShot", versionScope)
            );
            assertTrue(exception.getMessage().contains("versionScope"));
        }
    }

    @Test
    void rejectsMalformedVersionScopes() {
        for (String versionScope : List.of(
                "banana",
                "release-candidate",
                "4..3",
                "4.3.1-",
                "1.20 to 1.21"
        )) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MigrationSource("CrackShot", versionScope)
            );
            assertTrue(exception.getMessage().contains("exact numeric version"));
        }
    }

    @Test
    void reportsManualActionsAsNotFullyConverted() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry("Ammo", MigrationConversionStatus.REQUIRES_USER_INPUT)),
                List.of("Choose an AFS ammunition definition")
        );

        assertFalse(report.isFullyConverted());
        assertEquals(1, report.requiredManualActions().size());
    }

    @Test
    void manualActionsKeepResolvedReportIncomplete() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry("Weapon.Direct", MigrationConversionStatus.DIRECT),
                        entry("Weapon.Transformed", MigrationConversionStatus.TRANSFORMED)
                ),
                List.of("Review the administrator mapping")
        );

        assertTrue(report.source().hasExplicitVersionScope());
        assertFalse(report.isFullyConverted());
        assertEquals(1, report.requiredManualActions().size());
    }

    @Test
    void doesNotTreatUnresolvedConversionStatusesAsFullyConverted() {
        MigrationReport approximate = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry("Weapon.Approximate", MigrationConversionStatus.APPROXIMATE)),
                List.of()
        );
        MigrationReport unknown = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry(
                        "Weapon.UnknownStatus",
                        MigrationEvidenceStatus.UNKNOWN,
                        MigrationConversionStatus.UNKNOWN,
                        Optional.empty()
                )),
                List.of()
        );
        MigrationReport unsupported = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry(
                        "Weapon.UnsupportedStatus",
                        MigrationEvidenceStatus.UNSUPPORTED,
                        MigrationConversionStatus.UNSUPPORTED,
                        Optional.empty()
                )),
                List.of()
        );
        MigrationReport userInput = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry(
                        "Weapon.UserInputStatus",
                        MigrationEvidenceStatus.CONFIRMED,
                        MigrationConversionStatus.REQUIRES_USER_INPUT,
                        Optional.empty()
                )),
                List.of("Choose an AFS mapping")
        );

        assertFalse(approximate.isFullyConverted());
        assertFalse(unknown.isFullyConverted());
        assertFalse(unsupported.isFullyConverted());
        assertFalse(userInput.isFullyConverted());
    }

    @Test
    void rejectsUserInputWithoutManualActions() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new MigrationReport(
                        new MigrationSource("CrackShot", "0.98"),
                        "0.1.0-alpha.1",
                        "0.1",
                        List.of(entry("Ammo", MigrationConversionStatus.REQUIRES_USER_INPUT)),
                        List.of()
                )
        );

        assertEquals(
                "REQUIRES_USER_INPUT entries require at least one requiredManualActions item",
                exception.getMessage()
        );
    }

    @Test
    void rejectsDuplicateSourcePaths() {
        MigrationReportEntry first = entry("Weapon.Item", MigrationConversionStatus.DIRECT);

        IllegalArgumentException identical = assertThrows(
                IllegalArgumentException.class,
                () -> new MigrationReport(
                        new MigrationSource("CrackShot", "0.98"),
                        "0.1.0-alpha.1",
                        "0.1",
                        List.of(first, first),
                        List.of()
                )
        );
        assertEquals(
                "entries must contain unique sourcePath values: Weapon.Item",
                identical.getMessage()
        );

        MigrationReportEntry conflicting = entry(
                "Weapon.Item",
                MigrationEvidenceStatus.UNKNOWN,
                MigrationConversionStatus.UNKNOWN,
                Optional.empty()
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new MigrationReport(
                        new MigrationSource("CrackShot", "0.98"),
                        "0.1.0-alpha.1",
                        "0.1",
                        List.of(first, conflicting),
                        List.of()
                )
        );
    }

    @Test
    void copiesReportCollections() {
        List<MigrationReportEntry> entries = new ArrayList<>();
        entries.add(entry("Info.Item_Type", MigrationConversionStatus.DIRECT));
        List<String> actions = new ArrayList<>();
        actions.add("Review output");

        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                entries,
                actions
        );

        entries.clear();
        actions.clear();

        assertEquals(1, report.entries().size());
        assertEquals(1, report.requiredManualActions().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> report.entries().add(
                        entry("Other", MigrationConversionStatus.UNKNOWN)
                )
        );
    }

    @Test
    void copiesRequiredManualActionsAndReturnsImmutableList() {
        List<String> actions = new ArrayList<>(List.of(
                "Review the source mapping",
                "Confirm the target ammunition"
        ));
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "0.98"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(entry("Ammo", MigrationConversionStatus.REQUIRES_USER_INPUT)),
                actions
        );

        actions.clear();

        assertEquals(
                List.of("Review the source mapping", "Confirm the target ammunition"),
                report.requiredManualActions()
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> report.requiredManualActions().add("Other action")
        );
    }

    @Test
    void rejectsBlankSourceMetadata() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new MigrationSource(" ", "1.0")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new MigrationReport(
                        new MigrationSource("CrackShot", "1.0"),
                        "",
                        "0.1",
                        List.of(),
                        List.of()
                )
        );
    }

    @Test
    void validatesRetrievalDateAsIso8601CalendarDate() {
        assertDoesNotThrow(() -> entryWithRetrievalDate("2026-12-27"));

        IllegalArgumentException impossibleDate = assertThrows(
                IllegalArgumentException.class,
                () -> entryWithRetrievalDate("2026-02-29")
        );
        assertEquals(
                "retrievalDate must be an ISO-8601 calendar date (YYYY-MM-DD)",
                impossibleDate.getMessage()
        );

        for (String retrievalDate : List.of("27-12-2026", "2026-12-27T00:00:00Z", " ")) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> entryWithRetrievalDate(retrievalDate)
            );
        }
    }

    @Test
    void exposesDeclaredStatusValues() {
        assertEquals(5, MigrationEvidenceStatus.values().length);
        assertEquals(6, MigrationConversionStatus.values().length);
        assertEquals(5, MigrationFixtureStatus.values().length);
    }

    @Test
    void requiresAfsTargetForResolvedConversions() {
        for (MigrationConversionStatus status : new MigrationConversionStatus[]{
                MigrationConversionStatus.DIRECT,
                MigrationConversionStatus.TRANSFORMED,
                MigrationConversionStatus.APPROXIMATE
        }) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> entry(
                            "Weapon.Damage",
                            MigrationEvidenceStatus.CONFIRMED,
                            status,
                            Optional.empty()
                    )
            );
            assertTrue(exception.getMessage().contains(status + " conversion requires"));
        }
    }

    @Test
    void keepsUnresolvedEntriesValidWithoutAfsTarget() {
        assertDoesNotThrow(() -> entry(
                "Weapon.Unknown",
                MigrationEvidenceStatus.UNKNOWN,
                MigrationConversionStatus.UNKNOWN,
                Optional.empty()
        ));
        assertDoesNotThrow(() -> entry(
                "Weapon.Ammo",
                MigrationEvidenceStatus.UNKNOWN,
                MigrationConversionStatus.REQUIRES_USER_INPUT,
                Optional.empty()
        ));
        assertDoesNotThrow(() -> entry(
                "Weapon.AmmoChoice",
                MigrationEvidenceStatus.CONFIRMED,
                MigrationConversionStatus.REQUIRES_USER_INPUT,
                Optional.empty()
        ));
    }

    @Test
    void rejectsUnknownEvidenceWithResolvedConversion() {
        for (MigrationConversionStatus status : new MigrationConversionStatus[]{
                MigrationConversionStatus.DIRECT,
                MigrationConversionStatus.TRANSFORMED,
                MigrationConversionStatus.APPROXIMATE,
                MigrationConversionStatus.UNSUPPORTED
        }) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> entry(
                            "Weapon.Unknown",
                            MigrationEvidenceStatus.UNKNOWN,
                            status,
                            Optional.of("firearm.unknown")
                    )
            );
            assertEquals(
                    "UNKNOWN evidence only permits UNKNOWN or REQUIRES_USER_INPUT conversion status",
                    exception.getMessage()
            );
        }
    }

    @Test
    void rejectsUnsupportedEvidenceWithConvertibleStatus() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> entry(
                        "Weapon.Region_Check",
                        MigrationEvidenceStatus.UNSUPPORTED,
                        MigrationConversionStatus.DIRECT,
                        Optional.of("firearm.region")
                )
        );

        assertEquals(
                "UNSUPPORTED evidence requires UNSUPPORTED conversion status",
                exception.getMessage()
        );
    }

    @Test
    void doesNotTreatEmptyReportAsFullyConverted() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(),
                List.of()
        );

        assertFalse(report.isFullyConverted());
        assertEquals(MigrationConversionStatus.values().length, report.conversionStatusCounts().size());
        assertTrue(report.conversionStatusCounts().values().stream().allMatch(count -> count == 0));
        assertEquals(MigrationEvidenceStatus.values().length, report.evidenceStatusCounts().size());
        assertTrue(report.evidenceStatusCounts().values().stream().allMatch(count -> count == 0));
    }

    @Test
    void preservesConversionStatusDeclarationOrderForEmptyAndPopulatedReports() {
        MigrationReport empty = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(),
                List.of()
        );
        MigrationReport populated = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry("Weapon.Unknown", MigrationConversionStatus.UNKNOWN),
                        entry("Weapon.Direct", MigrationConversionStatus.DIRECT)
                ),
                List.of()
        );
        List<MigrationConversionStatus> expectedOrder = List.of(MigrationConversionStatus.values());

        assertEquals(expectedOrder, List.copyOf(empty.conversionStatusCounts().keySet()));
        assertEquals(expectedOrder, List.copyOf(populated.conversionStatusCounts().keySet()));
    }

    @Test
    void countsEveryConversionStatusAndReturnsImmutableMap() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry("Weapon.Item", MigrationConversionStatus.DIRECT),
                        entry("Weapon.Shoot", MigrationConversionStatus.TRANSFORMED),
                        entry("Weapon.Effect", MigrationConversionStatus.UNKNOWN),
                        entry("Weapon.Region", MigrationConversionStatus.UNSUPPORTED)
                ),
                List.of()
        );

        Map<MigrationConversionStatus, Integer> counts = report.conversionStatusCounts();

        assertEquals(1, counts.get(MigrationConversionStatus.DIRECT));
        assertEquals(1, counts.get(MigrationConversionStatus.TRANSFORMED));
        assertEquals(1, counts.get(MigrationConversionStatus.UNSUPPORTED));
        assertEquals(0, counts.get(MigrationConversionStatus.APPROXIMATE));
        assertEquals(
                report.entries().size(),
                counts.values().stream().mapToInt(Integer::intValue).sum()
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> counts.put(MigrationConversionStatus.DIRECT, 10)
        );
    }

    @Test
    void preservesEvidenceStatusDeclarationOrderForEmptyAndPopulatedReports() {
        MigrationReport empty = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(),
                List.of()
        );
        MigrationReport populated = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry(
                                "Weapon.Unknown",
                                MigrationEvidenceStatus.UNKNOWN,
                                MigrationConversionStatus.UNKNOWN,
                                Optional.empty()
                        ),
                        entry(
                                "Weapon.Item",
                                MigrationEvidenceStatus.CONFIRMED,
                                MigrationConversionStatus.DIRECT,
                                Optional.of("firearm.id")
                        )
                ),
                List.of()
        );
        List<MigrationEvidenceStatus> expectedOrder = List.of(MigrationEvidenceStatus.values());

        assertEquals(expectedOrder, List.copyOf(empty.evidenceStatusCounts().keySet()));
        assertEquals(expectedOrder, List.copyOf(populated.evidenceStatusCounts().keySet()));
    }

    @Test
    void countsEveryEvidenceStatusAndReturnsImmutableMap() {
        MigrationReport report = new MigrationReport(
                new MigrationSource("CrackShot", "Unknown"),
                "0.1.0-alpha.1",
                "0.1",
                List.of(
                        entry(
                                "Weapon.Item",
                                MigrationEvidenceStatus.CONFIRMED,
                                MigrationConversionStatus.DIRECT,
                                Optional.of("firearm.id")
                        ),
                        entry(
                                "Weapon.Shoot",
                                MigrationEvidenceStatus.INFERRED,
                                MigrationConversionStatus.TRANSFORMED,
                                Optional.of("firearm.shoot")
                        ),
                        entry(
                                "Weapon.Effect",
                                MigrationEvidenceStatus.UNKNOWN,
                                MigrationConversionStatus.UNKNOWN,
                                Optional.empty()
                        ),
                        entry(
                                "Weapon.Region",
                                MigrationEvidenceStatus.UNSUPPORTED,
                                MigrationConversionStatus.UNSUPPORTED,
                                Optional.empty()
                        ),
                        entry(
                                "Weapon.User",
                                MigrationEvidenceStatus.USER_PROVIDED,
                                MigrationConversionStatus.REQUIRES_USER_INPUT,
                                Optional.empty()
                        )
                ),
                List.of("Choose the user-provided weapon mapping")
        );

        Map<MigrationEvidenceStatus, Integer> counts = report.evidenceStatusCounts();

        assertEquals(1, counts.get(MigrationEvidenceStatus.CONFIRMED));
        assertEquals(1, counts.get(MigrationEvidenceStatus.INFERRED));
        assertEquals(1, counts.get(MigrationEvidenceStatus.UNKNOWN));
        assertEquals(1, counts.get(MigrationEvidenceStatus.UNSUPPORTED));
        assertEquals(1, counts.get(MigrationEvidenceStatus.USER_PROVIDED));
        assertEquals(
                report.entries().size(),
                counts.values().stream().mapToInt(Integer::intValue).sum()
        );
        assertThrows(
                UnsupportedOperationException.class,
                () -> counts.put(MigrationEvidenceStatus.CONFIRMED, 10)
        );
    }

    private static MigrationReportEntry entry(
            String sourcePath,
            MigrationConversionStatus conversionStatus
    ) {
        return entry(
                sourcePath,
                MigrationEvidenceStatus.CONFIRMED,
                conversionStatus,
                Optional.of("firearm.id")
        );
    }

    private static MigrationReportEntry entry(
            String sourcePath,
            MigrationEvidenceStatus evidenceStatus,
            MigrationConversionStatus conversionStatus,
            Optional<String> afsPath
    ) {
        return entry(sourcePath, evidenceStatus, conversionStatus, afsPath, "2026-12-27");
    }

    private static MigrationReportEntry entry(
            String sourcePath,
            MigrationEvidenceStatus evidenceStatus,
            MigrationConversionStatus conversionStatus,
            Optional<String> afsPath,
            String retrievalDate
    ) {
        return new MigrationReportEntry(
                sourcePath,
                "String",
                "Documented source value",
                evidenceStatus,
                conversionStatus,
                afsPath,
                "https://example.invalid/source",
                retrievalDate,
                "Validate against the source schema",
                MigrationFixtureStatus.MISSING,
                "Version-specific behavior may differ",
                "Advanced behavior is not represented"
        );
    }

    private static MigrationReportEntry entryWithRetrievalDate(String retrievalDate) {
        return entry(
                "Weapon.Item",
                MigrationEvidenceStatus.CONFIRMED,
                MigrationConversionStatus.UNKNOWN,
                Optional.empty(),
                retrievalDate
        );
    }
}
