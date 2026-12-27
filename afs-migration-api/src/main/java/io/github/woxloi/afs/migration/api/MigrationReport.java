package io.github.woxloi.afs.migration.api;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable report produced by a migration operation.
 *
 * @param source source plugin and version scope
 * @param converterVersion converter version that produced the report
 * @param afsSchemaVersion AFS schema version targeted by the report
 * @param entries ordered field-level evidence and conversion entries
 * @param requiredManualActions actions that an administrator must perform
 */
public record MigrationReport(
        MigrationSource source,
        String converterVersion,
        String afsSchemaVersion,
        List<MigrationReportEntry> entries,
        List<String> requiredManualActions
) {
    public MigrationReport {
        Objects.requireNonNull(source, "source");
        requireText(converterVersion, "converterVersion");
        requireText(afsSchemaVersion, "afsSchemaVersion");
        entries = List.copyOf(Objects.requireNonNull(entries, "entries"));
        requireUniqueSourcePaths(entries);
        requiredManualActions = copyTextList(requiredManualActions, "requiredManualActions");
        requireManualActionsForUserInput(entries, requiredManualActions);
    }

    /**
     * Returns whether every entry has a direct or transformed conversion and
     * no manual action remains.
     *
     * @return true when the report has no unresolved conversion outcome
     */
    public boolean isFullyConverted() {
        return source.hasExplicitVersionScope()
                && !entries.isEmpty()
                && requiredManualActions.isEmpty()
                && entries.stream().allMatch(entry ->
                entry.conversionStatus() == MigrationConversionStatus.DIRECT
                        || entry.conversionStatus() == MigrationConversionStatus.TRANSFORMED
        );
    }

    /**
     * Counts report entries by conversion status, including statuses with zero entries.
     *
     * @return immutable counts in enum declaration order
     */
    public Map<MigrationConversionStatus, Integer> conversionStatusCounts() {
        EnumMap<MigrationConversionStatus, Integer> counts =
                new EnumMap<>(MigrationConversionStatus.class);
        for (MigrationConversionStatus status : MigrationConversionStatus.values()) {
            counts.put(status, 0);
        }
        for (MigrationReportEntry entry : entries) {
            MigrationConversionStatus status = entry.conversionStatus();
            counts.put(status, counts.get(status) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    /**
     * Counts report entries by evidence status, including statuses with zero entries.
     *
     * @return immutable counts in enum declaration order
     */
    public Map<MigrationEvidenceStatus, Integer> evidenceStatusCounts() {
        EnumMap<MigrationEvidenceStatus, Integer> counts =
                new EnumMap<>(MigrationEvidenceStatus.class);
        for (MigrationEvidenceStatus status : MigrationEvidenceStatus.values()) {
            counts.put(status, 0);
        }
        for (MigrationReportEntry entry : entries) {
            MigrationEvidenceStatus status = entry.evidenceStatus();
            counts.put(status, counts.get(status) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    private static void requireUniqueSourcePaths(List<MigrationReportEntry> entries) {
        Set<String> sourcePaths = new HashSet<>();
        for (MigrationReportEntry entry : entries) {
            if (!sourcePaths.add(entry.sourcePath())) {
                throw new IllegalArgumentException(
                        "entries must contain unique sourcePath values: " + entry.sourcePath()
                );
            }
        }
    }

    private static void requireManualActionsForUserInput(
            List<MigrationReportEntry> entries,
            List<String> requiredManualActions
    ) {
        boolean requiresUserInput = entries.stream().anyMatch(entry ->
                entry.conversionStatus() == MigrationConversionStatus.REQUIRES_USER_INPUT
        );
        if (requiresUserInput && requiredManualActions.isEmpty()) {
            throw new IllegalArgumentException(
                    "REQUIRES_USER_INPUT entries require at least one requiredManualActions item"
            );
        }
    }

    private static List<String> copyTextList(List<String> values, String name) {
        Objects.requireNonNull(values, name);
        List<String> copy = List.copyOf(values);
        copy.forEach(value -> requireText(value, name + " entry"));
        return copy;
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
