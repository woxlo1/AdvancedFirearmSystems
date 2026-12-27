package io.github.woxloi.afs.migration.api;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable field-level migration evidence and conversion result.
 *
 * @param sourcePath full source configuration path
 * @param typeAndValues source type and accepted values, or Unknown
 * @param meaning documented meaning, or Unknown
 * @param evidenceStatus source evidence confidence
 * @param conversionStatus conversion outcome
 * @param afsPath optional AFS target path
 * @param sourceReference URL or authorized fixture reference
 * @param retrievalDate ISO-8601 date on which the source was reviewed
 * @param validation source and output validation rule
 * @param fixtureStatus fixture evidence state
 * @param limitations version and mapping limitations
 * @param behavioralGaps behavior not represented by this record
 */
public record MigrationReportEntry(
        String sourcePath,
        String typeAndValues,
        String meaning,
        MigrationEvidenceStatus evidenceStatus,
        MigrationConversionStatus conversionStatus,
        Optional<String> afsPath,
        String sourceReference,
        String retrievalDate,
        String validation,
        MigrationFixtureStatus fixtureStatus,
        String limitations,
        String behavioralGaps
) {
    public MigrationReportEntry {
        requireText(sourcePath, "sourcePath");
        requireText(typeAndValues, "typeAndValues");
        requireText(meaning, "meaning");
        Objects.requireNonNull(evidenceStatus, "evidenceStatus");
        Objects.requireNonNull(conversionStatus, "conversionStatus");
        afsPath = Objects.requireNonNull(afsPath, "afsPath").map(path -> {
            requireText(path, "afsPath");
            return path;
        });
        validateStatusInvariant(evidenceStatus, conversionStatus, afsPath);
        requireText(sourceReference, "sourceReference");
        validateRetrievalDate(retrievalDate);
        requireText(validation, "validation");
        Objects.requireNonNull(fixtureStatus, "fixtureStatus");
        requireText(limitations, "limitations");
        requireText(behavioralGaps, "behavioralGaps");
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }

    private static void validateRetrievalDate(String value) {
        requireText(value, "retrievalDate");
        try {
            LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "retrievalDate must be an ISO-8601 calendar date (YYYY-MM-DD)",
                    exception
            );
        }
    }

    private static void validateStatusInvariant(
            MigrationEvidenceStatus evidenceStatus,
            MigrationConversionStatus conversionStatus,
            Optional<String> afsPath
    ) {
        if (requiresAfsPath(conversionStatus) && afsPath.isEmpty()) {
            throw new IllegalArgumentException(
                    conversionStatus + " conversion requires a non-empty afsPath"
            );
        }
        if (evidenceStatus == MigrationEvidenceStatus.UNSUPPORTED
                && conversionStatus != MigrationConversionStatus.UNSUPPORTED) {
            throw new IllegalArgumentException(
                    "UNSUPPORTED evidence requires UNSUPPORTED conversion status"
            );
        }
        if (evidenceStatus == MigrationEvidenceStatus.UNKNOWN
                && conversionStatus != MigrationConversionStatus.UNKNOWN
                && conversionStatus != MigrationConversionStatus.REQUIRES_USER_INPUT) {
            throw new IllegalArgumentException(
                    "UNKNOWN evidence only permits UNKNOWN or REQUIRES_USER_INPUT conversion status"
            );
        }
    }

    private static boolean requiresAfsPath(MigrationConversionStatus conversionStatus) {
        return conversionStatus == MigrationConversionStatus.DIRECT
                || conversionStatus == MigrationConversionStatus.TRANSFORMED
                || conversionStatus == MigrationConversionStatus.APPROXIMATE;
    }
}
