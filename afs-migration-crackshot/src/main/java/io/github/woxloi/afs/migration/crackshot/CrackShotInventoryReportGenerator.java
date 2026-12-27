package io.github.woxloi.afs.migration.crackshot;

import io.github.woxloi.afs.migration.api.MigrationConversionStatus;
import io.github.woxloi.afs.migration.api.MigrationConverter;
import io.github.woxloi.afs.migration.api.MigrationEvidenceStatus;
import io.github.woxloi.afs.migration.api.MigrationFixtureStatus;
import io.github.woxloi.afs.migration.api.MigrationReport;
import io.github.woxloi.afs.migration.api.MigrationReportEntry;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Creates an evidence-aware field inventory without converting source values.
 */
public final class CrackShotInventoryReportGenerator
        implements MigrationConverter<CrackShotDocument> {
    private static final String SOURCE_REFERENCE =
            "https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot";
    private static final String MANUAL_ACTION =
            "Provide the exact CrackShot version and an authorized or public fixture before conversion.";

    private final String converterVersion;
    private final String afsSchemaVersion;
    private final String retrievalDate;

    public CrackShotInventoryReportGenerator(String converterVersion, String afsSchemaVersion) {
        this(converterVersion, afsSchemaVersion, LocalDate.now().toString());
    }

    public CrackShotInventoryReportGenerator(
            String converterVersion,
            String afsSchemaVersion,
            String retrievalDate
    ) {
        requireText(converterVersion, "converterVersion");
        requireText(afsSchemaVersion, "afsSchemaVersion");
        requireText(retrievalDate, "retrievalDate");
        this.converterVersion = converterVersion;
        this.afsSchemaVersion = afsSchemaVersion;
        this.retrievalDate = retrievalDate;
    }

    /**
     * Inventories every source field while retaining explicit Unknown statuses.
     *
     * @param document parsed source document
     * @return report with no claimed AFS mappings
     */
    @Override
    public MigrationReport convert(CrackShotDocument document) {
        Objects.requireNonNull(document, "document");
        List<MigrationReportEntry> entries = new ArrayList<>();
        for (CrackShotWeaponDocument weapon : document.weapons()) {
            appendValue(entries, weapon.id(), weapon.fields());
        }
        return new MigrationReport(
                document.source(),
                converterVersion,
                afsSchemaVersion,
                entries,
                List.of(MANUAL_ACTION)
        );
    }

    private void appendValue(List<MigrationReportEntry> entries, String path, Object value) {
        if (value instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                entries.add(entry(path, "mapping (empty)"));
                return;
            }
            for (Map.Entry<?, ?> child : map.entrySet()) {
                appendValue(entries, path + "." + child.getKey(), child.getValue());
            }
            return;
        }
        if (value instanceof List<?> list) {
            if (list.isEmpty()) {
                entries.add(entry(path, "list (empty)"));
                return;
            }
            for (int index = 0; index < list.size(); index++) {
                appendValue(entries, path + "[" + index + "]", list.get(index));
            }
            return;
        }
        entries.add(entry(path, valueType(value)));
    }

    private MigrationReportEntry entry(String path, String typeAndValues) {
        return new MigrationReportEntry(
                path,
                typeAndValues,
                "Source meaning is not established by the parser-only inventory.",
                MigrationEvidenceStatus.UNKNOWN,
                MigrationConversionStatus.UNKNOWN,
                Optional.empty(),
                SOURCE_REFERENCE,
                retrievalDate,
                "Not defined until an exact source version and fixture are reviewed.",
                MigrationFixtureStatus.MISSING,
                "Source version is Unknown; this input is not a compatibility fixture.",
                "No AFS mapping or runtime semantics have been verified."
        );
    }

    private static String valueType(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName();
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
