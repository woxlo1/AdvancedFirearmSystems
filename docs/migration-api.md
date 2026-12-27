# Migration API Contract

The afs-migration-api module contains Paper-independent contracts shared by future source-plugin converters.

## Implemented contracts

- MigrationSource identifies a source plugin and accepts a numeric exact version, numeric explicit range, or `Unknown` scope; malformed version labels and non-version placeholders such as `latest` and `TBD` are rejected.
- MigrationEvidenceStatus records whether a source statement is Confirmed, Inferred, User-provided, Unknown, or Unsupported.
- MigrationConversionStatus records Direct, Transformed, Approximate, Requires user input, Unsupported, or Unknown outcomes.
- MigrationFixtureStatus records missing, synthetic, public, authorized user-provided, or rejected fixture state.
- MigrationReportEntry records one ordered field-level evidence and conversion result.
- MigrationReportEntry.retrievalDate uses an ISO-8601 calendar date in `YYYY-MM-DD` form.
- MigrationReport records source metadata, converter version, AFS schema version, ordered entries, and required manual actions.
- MigrationConverter defines the source-document-to-report boundary for future converters.

The report preserves unknown and unsupported outcomes. It does not silently drop source fields. Entry and action lists are defensively copied and retain insertion order. Source paths must be unique within one report; duplicate paths are rejected by exact string comparison, and path syntax normalization is outside this API contract.

## Entry status invariants

The API rejects a `Direct`, `Transformed`, or `Approximate` entry without a non-empty `afsPath`, because each resolved conversion must identify its AFS target. An `Unsupported` evidence status must use the `Unsupported` conversion status. `Unknown` and `Requires user input` entries may omit `afsPath` so incomplete research remains representable. These invariants describe report consistency; they do not declare runtime or source-plugin compatibility. Unknown evidence may only remain Unknown or require user input; an AFS path alone does not establish source evidence or a resolved conversion.

A report is fully converted only when its source has an explicit version scope, it contains at least one entry, every entry is `Direct` or `Transformed`, and no required manual action remains. The `Unknown` version scope is research-only and cannot establish conversion completeness. An empty report is not evidence of conversion completeness; full conversion is a report-integrity result, not a runtime compatibility claim. A report containing `Requires user input` entries must include at least one non-blank `requiredManualActions` item; those actions document pending choices and do not make the report fully converted.

## Converter SPI boundary

`MigrationConverter<S>` is a functional, Paper-independent contract. It accepts a source-document value supplied by the caller and returns a `MigrationReport`. The generic source type keeps YAML parsing, fixture loading, source-plugin dependencies, and file access outside the API module.

The SPI does not select source-plugin versions, validate a complete AFS configuration, prove lossless conversion, or declare runtime compatibility. Implementations must preserve unresolved, unsupported, approximate, and user-input-required outcomes in the returned report.

## Report status counts

`MigrationReport.conversionStatusCounts()` returns an immutable count for every `MigrationConversionStatus`, including statuses with zero entries. The counts sum to the report entry count and preserve Unknown, Unsupported, Approximate, and Requires user input outcomes.

`MigrationReport.evidenceStatusCounts()` returns an immutable count for every `MigrationEvidenceStatus`, including statuses with zero entries. These counts make the provenance mix explicit, including Confirmed, Inferred, User-provided, Unknown, and Unsupported records.

Both methods are report metadata only. They are not compatibility percentages, supported-version claims, or runtime validation results. A coverage display must still state the source version scope, denominator, retrieval date, and known gaps according to the migration evidence format.

## Deferred behavior

This module does not:

- Parse YAML or other source files.
- Read or write files.
- Implement any source-plugin converter.
- Validate a complete AFS configuration schema.
- Integrate with Paper, Bukkit, source-plugin runtimes, storage, or a CLI.
- Include JARs, resource packs, models, sounds, or copied third-party content.

Future converters must use the evidence and coverage rules in docs/migration/evidence-format.md. A report is not a compatibility declaration; runtime and fixture-backed verification remain separate concerns.
