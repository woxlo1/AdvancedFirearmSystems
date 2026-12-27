# Migration Evidence Record Format

This document defines the evidence and coverage record used by AFS migration research. It does not define a converter API and does not claim runtime compatibility.

## Status vocabulary

### Evidence status

Every record has exactly one evidence status:

| Status | Meaning |
| --- | --- |
| Confirmed | Directly stated by an identified public source or directly verified in an authorized fixture. |
| Inferred | A constrained interpretation supported by multiple Confirmed records; the inference and sources must be stated. |
| User-provided | Supplied by an authorized user with the origin and sharing permission recorded. |
| Unknown | The source meaning, value set, version behavior, or mapping is not established. |
| Unsupported | The behavior is understood enough to state that the current AFS scope intentionally does not convert it. |

Evidence status is not the same as conversion status. A Confirmed source field can still be Unsupported by AFS.

### Conversion status

Every field-level record has exactly one conversion status for the selected AFS scope:

| Status | Meaning |
| --- | --- |
| Direct | The source value has an evidence-backed AFS equivalent without semantic change. |
| Transformed | A documented, testable conversion changes representation or units. |
| Approximate | AFS cannot preserve all source behavior; the report must include a warning. |
| Requires user input | Safe conversion needs an administrator choice or additional source information. |
| Unsupported | The current AFS scope intentionally does not convert the field. |
| Unknown | A conversion decision cannot be made because source behavior or the AFS target is not understood. |

Direct, Transformed, Approximate, Requires user input, Unsupported, and Unknown are mutually exclusive for one field and version scope.

## Canonical evidence record

Use one record per source plugin, version scope, and field key path. A module-level record may be used during early research, but it must be marked with granularity module and must not be counted as a field-level record.

| Field | Required value |
| --- | --- |
| Source plugin | Exact source-plugin name. |
| Source version scope | Numeric exact version, numeric explicit version range, or `Unknown`; examples include `4.3.1`, `0.98.x`, `4.x`, and `1.20-1.21`; malformed labels and non-version placeholders are invalid; do not silently merge versions. |
| Granularity | field or module. |
| Key path | Full source configuration path, including the weapon/module path where known. |
| Type and accepted values | Confirmed type and accepted values, or Unknown. |
| Meaning | Source meaning, or an explicit Unknown statement. |
| Source reference | URL or authorized fixture identifier. |
| Retrieval date | ISO-8601 calendar date in `YYYY-MM-DD` form on which the source was reviewed. |
| Evidence status | One status from the evidence vocabulary. |
| AFS equivalent | Target field, target concept, or None identified. |
| Conversion status | One status from the conversion vocabulary. |
| Validation | Source and output validation rule, or Not defined. |
| Fixture status | missing, synthetic, public, or authorized-user-provided. |
| Limitations | Version, behavior, licensing, or mapping limitations. |
| Behavioral gaps | Known behavior not represented by the record. |

A source URL must point to the documentation used for the statement. A fixture reference must identify origin, permission status, sanitization status, and the source version claimed by its owner.

## Coverage counting rules

Coverage is research coverage, not runtime compatibility.

For one source plugin and one explicit version scope:

1. The denominator is the number of distinct field-level records in the inventory, including records whose conversion status is Unknown, Unsupported, Approximate, or Requires user input.
2. Module-level records are excluded from the denominator and reported separately as research progress.
3. A field is counted once per source key path and version scope. The same key path in two version scopes counts as two records.
4. A field with multiple accepted values remains one record unless the values have different meanings or conversion outcomes that require separate validation.
5. Conversion-status counts must sum to the field-level denominator.
6. A percentage may be shown only after the denominator, version scope, and counting date are shown.
7. A conversion percentage must not be called compatibility. Runtime compatibility requires separate build and server evidence.
8. Fields not yet discovered are not included in the denominator; the inventory must state that the denominator is incomplete.
9. Unknown source behavior must not be moved to Unsupported merely to increase a conversion count.
10. An inventory marked module inventory must not display field-level percentages.

## Research progress states

Use these states independently of conversion status:

| Research state | Meaning |
| --- | --- |
| Not started | No source inventory exists. |
| Module inventory | Documented modules or areas exist, but field-level denominator is incomplete. |
| Field inventory | Field-level records exist for the declared version scope; gaps are listed. |
| Fixture-backed | At least one permitted fixture covers the declared scenario. |
| Converter-tested | A converter and tests exist for the declared records. |

None of these states means Supported.

## Version and fixture rules

- Do not merge records across versions unless the source explicitly establishes equivalence.
- If a version is not known, use Unknown and list the evidence needed to resolve it.
- Synthetic fixtures must be labeled synthetic and cannot be presented as real-world compatibility proof.
- User-provided fixtures require authorization, sanitization, origin, and permission notes before commit.
- Public fixtures require a public URL and any relevant license or use restriction.
- Missing fixtures remain missing; do not infer fixture coverage from documentation alone.

## Reporting requirements

Future inventories and converter reports must keep these categories separate:

- Invalid source values.
- Unknown source fields.
- Unsupported AFS mappings.
- Approximate mappings and warnings.
- Values requiring user input.
- Behavioral gaps.
- Version conflicts.
- Missing or unauthorized fixtures.

Unknown data must be preserved in the report or explicitly listed as not observed. It must never be silently dropped.
