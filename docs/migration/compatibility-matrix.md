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
| CrackShotPlus | [Initial module inventory](crackshotplus.md) | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |
| WeaponMechanics | [Initial module inventory](weaponmechanics.md) | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |
| WeaponMechanics | [Pinned v4.3.1 configuration evidence](weaponmechanics.md#version-pinned-v431-configuration-evidence) | v4.3.1 | 35 | 0 | 0 | 0 | 0 | 0 | 35 | Missing | Not started |
| WeaponMechanicsPlus | [Initial module inventory](weaponmechanicsplus.md) | Unknown | Not established | Not established | Not established | Not established | Not established | Not established | Not established | Missing | Not started |

All four initial module inventories are now present in main. They remain research documents and do not establish field-level conversion coverage or runtime compatibility.

The pinned WeaponMechanics v4.3.1 inventory contains exactly 35 field-level records. They confirm source key-path presence at a commit-pinned source only; all conversion statuses are Unknown and all fixture statuses are Missing. The inventory is incomplete and does not establish runtime compatibility, Java/Minecraft/Paper support, or a Supported status.

## Public version candidates

The following candidates are planning inputs recorded from public release or distribution evidence. They are not Supported, Verified, or fixture-backed entries:

| Source plugin | Candidate | Evidence class | Compatibility state |
| --- | --- | --- | --- |
| CrackShot | 0.98.12 | Public distribution listing | Unknown; exact artifact, platform behavior, and fixture remain unverified |
| CrackShotPlus | 1.108 | Public distribution listing; upstream documentation archived | Unknown; dependency pairing, provenance, platform behavior, and paired fixture remain unverified |
| WeaponMechanics | 4.3.1 | Upstream GitHub release | Unknown; dependency pairing, schema, platform behavior, and fixture remain unverified |
| WeaponMechanicsPlus | 2.0.2 | Public inactive/unavailable distribution listing | Unknown; upstream release provenance, dependency pairing, platform behavior, and paired fixture remain unverified |

The Pluginify WMP product page separately reports 2.3.2 and 1.21.11 claims. They are time-sensitive product-page evidence only and do not add a v2.3.2 field-inventory scope or establish an exact artifact, release-pinned schema, WeaponMechanics/MechanicsCore pairing, AFS support, runtime behavior, or fixture coverage.

Candidate values and product-page claims must not be used to change the matrix's Unknown, Missing, or Not started states. See [source-plugin research status](sources.md) for the source links and unresolved checks.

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
| Source version scope | Numeric exact version, numeric explicit version range, or \`Unknown\` for unresolved research; \`Unknown\` is not an explicit version scope. Valid examples include \`4.3.1\`, \`0.98.x\`, \`4.x\`, and \`1.20-1.21\`. Malformed labels, non-version placeholders, and leading or trailing whitespace are invalid. See [Migration API Contract](../migration-api.md). |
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

The `afs-migration-api` module already provides Paper-independent `MigrationSource`, evidence and conversion status, `MigrationReport`, and `MigrationConverter` contracts. These contracts preserve Unknown, Unsupported, Approximate, and user-input-required outcomes; they do not establish source-plugin or platform compatibility.

1. Convert the module inventories into field-level records only when the source key path and version scope are known.
2. Keep each source-plugin version scope separate where settings differ.
3. Request only the minimal sanitized fixtures needed for unknown or version-specific behavior.
4. Align selected field records with the implemented migration API and AFS configuration schema as those records become evidence-complete.
5. Implement source-specific converters only for declared version scopes with sufficient evidence and an explicit unresolved-field policy.
6. Add converter tests only after the selected schema, converter scope, and permitted fixtures are available.
