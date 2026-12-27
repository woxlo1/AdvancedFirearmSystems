# Migration Compatibility Matrix

Research snapshot: 2026-12-27.

This matrix tracks migration research coverage, not runtime compatibility. A field is counted only after its key path, accepted values, meaning, source evidence, AFS mapping, validation, fixture, and limitations are recorded.

## Coverage rules

For each source plugin and version range, record:

- Documented fields inventoried.
- Direct mappings.
- Transformed mappings.
- Approximate mappings.
- Unsupported fields.
- Fields requiring user input.
- Fields not yet understood.
- Test fixture coverage.
- Known behavioral gaps.

Until an inventory is completed, values remain **Not started** rather than being represented as a compatibility percentage.

## Current matrix

| Source plugin | Version scope | Documented fields inventoried | Direct | Transformed | Approximate | Unsupported | Requires user input | Not yet understood | Fixture status | Test status |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| CrackShot | Unknown | Not started | Not started | Not started | Not started | Not started | Not started | Not started | Missing | Not started |
| CrackShotPlus | 1.108 published listing; supported range unknown | Not started | Not started | Not started | Not started | Not started | Not started | Not started | Missing | Not started |
| WeaponMechanics | 4.1.0 documentation example; supported range unknown | Not started | Not started | Not started | Not started | Not started | Not started | Not started | Missing | Not started |
| WeaponMechanicsPlus | Unknown | Not started | Not started | Not started | Not started | Not started | Not started | Not started | Missing | Not started |

## Interpretation

- "Direct" means the source value has an evidence-backed equivalent with no semantic change.
- "Transformed" means a documented conversion is required and its rule is testable.
- "Approximate" means the AFS result cannot preserve all source behavior and must produce a warning.
- "Unsupported" means the current project scope intentionally does not convert the field.
- "Requires user input" means conversion cannot safely choose a value without administrator input.
- "Not yet understood" means the source behavior or key meaning is not sufficiently documented.
- "Missing" fixture status means no authorized minimal fixture is available in the repository.
- "Not started" test status means no converter or fixture test exists.

Unknown fields must not be silently dropped. A future converter report must list them separately from invalid values, approximations, and unsupported settings.

## Required evidence per field

Each future inventory entry must include:

| Field | Requirement |
|---|---|
| Source plugin | Exact plugin name |
| Source version | Exact version or explicit version range |
| Key path | Full configuration path |
| Type and values | Confirmed type and accepted values |
| Meaning | Documented meaning or explicit Unknown |
| Source | URL or authorized fixture reference |
| Confidence | Confirmed, Inferred, User-provided, Unknown, or Unsupported |
| AFS equivalent | Target field or explicit absence |
| Conversion type | Direct, Transformed, Approximate, Unsupported, or Requires user input |
| Validation | Input and output validation rule |
| Fixture | Synthetic, public, or authorized user-provided reference |
| Limitations | Known behavioral or version limitations |

## Next research steps

1. Establish the AFS configuration schema.
2. Inventory CrackShot fields from the public guide.
3. Inventory CrackShotPlus fields independently from CrackShot.
4. Inventory WeaponMechanics fields by module and version.
5. Inventory WeaponMechanicsPlus attachments, modifiers, and firemodes separately.
6. Add clearly labeled synthetic fixtures where public documentation is sufficient.
7. Request only the minimal sanitized user fixtures needed for unknown or version-specific behavior.
8. Add converter tests only after the migration API and schema exist.
