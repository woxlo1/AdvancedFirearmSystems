# Migration Compatibility Matrix

Research snapshot: 2026-12-27.

This matrix tracks migration research coverage, not runtime compatibility. It must not be used to declare an AFS Supported source-plugin, Minecraft, Paper, or Java version.

## Coverage rules

For each source plugin and explicit version scope, count only field-level records. A field-level record requires a source key path, version scope, evidence status, source reference, meaning, AFS mapping status, validation, fixture status, and limitations.

Module-level inventories show research progress but are excluded from field-level denominators. Do not present a percentage until the denominator, version scope, and counting date are explicit.

See [Migration Evidence Record Format](evidence-format.md) for the canonical record, status vocabulary, and counting rules.

## Current matrix

| Source plugin | Research inventory | Version scope | Field denominator | Direct | Transformed | Approximate | Unsupported | Requires user input | Unknown | Fixture status | Converter test status |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| CrackShot | [Initial module inventory](crackshot.md) | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |
| CrackShotPlus | Module inventory documented in [PR #14](https://github.com/woxlo1/AdvancedFirearmSystems/pull/14); not merged into main | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |
| WeaponMechanics | Module inventory documented in [PR #16](https://github.com/woxlo1/AdvancedFirearmSystems/pull/16); not merged into main | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |
| WeaponMechanicsPlus | Module inventory documented in [PR #18](https://github.com/woxlo1/AdvancedFirearmSystems/pull/18); not merged into main | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |

The three pending PR links identify research that has been reviewed and CI-verified but is not yet part of main. Their contents must not be treated as merged project documentation until the PRs are merged.

## Interpretation

- **Direct** means the source value has an evidence-backed equivalent with no semantic change.
- **Transformed** means a documented conversion is required and its rule is testable.
- **Approximate** means the AFS result cannot preserve all source behavior and must produce a warning.
- **Unsupported** means the current project scope intentionally does not convert the field.
- **Requires user input** means conversion cannot safely choose a value without administrator input.
- **Unknown** means the source behavior or key meaning is not sufficiently documented.
- **Missing** fixture status means no authorized minimal fixture is available in the repository.
- **Not started** converter test status means no converter or fixture test exists.

These conversion categories are mutually exclusive for one field and version scope. Their counts must sum to the declared field denominator.

Unknown fields must not be silently dropped. A future converter report must list them separately from invalid values, approximations, unsupported settings, and fields requiring user input.

## Research progress

The current documents are module-level inventories. They identify source areas and limitations but do not establish complete field-level denominators.

The following are explicitly not claimed:

- Complete configuration coverage.
- A source-plugin version support range.
- AFS runtime compatibility with any source plugin.
- Conversion percentages.
- Fixture-backed compatibility.
- Paper server validation.

## Required evidence per field

Each future field-level inventory entry must include:

| Field | Requirement |
|---|---|
| Source plugin | Exact plugin name. |
| Source version scope | Exact version or explicit version range, or Unknown with an open question. |
| Granularity | field or module; module rows are excluded from field denominators. |
| Key path | Full configuration path. |
| Type and values | Confirmed type and accepted values, or Unknown. |
| Meaning | Documented meaning or explicit Unknown. |
| Source reference | URL or authorized fixture reference. |
| Retrieval date | Date the source was reviewed. |
| Evidence status | Confirmed, Inferred, User-provided, Unknown, or Unsupported. |
| AFS equivalent | Target field or explicit absence. |
| Conversion status | Direct, Transformed, Approximate, Unsupported, Requires user input, or Unknown. |
| Validation | Input and output validation rule, or Not defined. |
| Fixture status | Missing, Synthetic, Public, or Authorized user-provided. |
| Limitations | Version and behavioral limitations. |
| Behavioral gaps | Known behavior not represented by the record. |

## Next research steps

1. Convert the module inventories into field-level records only when the source key path and version scope are known.
2. Keep each source-plugin version scope separate where settings differ.
3. Request only the minimal sanitized fixtures needed for unknown or version-specific behavior.
4. Define the migration API after the evidence format and AFS configuration schema exist.
5. Add converter tests only after the migration API and schema exist.
