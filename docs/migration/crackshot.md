# CrackShot Configuration Schema Inventory

Status: research-only; no CrackShot converter is implemented.

Fixture intake is governed by the [migration fixture request and review checklist](fixture-request.md) and [fixture intake template](fixture-intake-template.md).

## Evidence policy

This inventory separates evidence from AFS design assumptions.

- **Confirmed**: stated by a cited public source.
- **Inferred**: a constrained interpretation of multiple confirmed statements.
- **User-provided**: supplied by an authorized user fixture or explanation.
- **Unknown**: not established by the sources reviewed.
- **Unsupported**: intentionally not converted by the current AFS scope.

Source review date: 2026-12-27.

### Sources

| Source | Type | License or use note | Retrieval status |
| --- | --- | --- | --- |
| https://www.curseforge.com/minecraft/bukkit-plugins/crackshot/files/6635698 | CrackShot project release page and version history | The page identifies the project license as All Rights Reserved. AFS copies no third-party content. | Reviewed |
| https://github-wiki-see.page/m/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot | Public mirror of the CrackShot project wiki | Community-hosted mirror; documentation evidence only. | Search extract reviewed; page was not directly re-openable in this session |

The source-plugin JAR was not downloaded, decompiled, or inspected.

## Confirmed source observations

### File and weapon organization

The public guide describes CrackShot weapon configuration as YAML organized under a weapons directory and allows multiple weapons in one file. The project release history also distinguishes general.yml from weapon configuration and records configuration changes by CrackShot version.

These observations do not establish that every historical version accepts the same file layout. Exact loader precedence and error behavior remain version-sensitive.

### Version observations

| Source version | Observation | Evidence | AFS consequence |
| --- | --- | --- | --- |
| 0.98 | The release page states compatibility with Minecraft versions above 1.7.2. | Confirmed | This is a CrackShot release statement, not an AFS support declaration. |
| 0.98 | Fully_Automatic was added and supports a documented shots-per-minute range. | Confirmed | Candidate transformed fire-rate mapping; interaction with other shooting nodes remains Unknown. |
| 0.98 | Run_Command was added to the Extras module. | Confirmed | Candidate command/effect mapping; AFS equivalent is Unknown and is not converted. |
| 0.98.8 | Non-numeric item IDs were added. | Confirmed | Item parsing must be version-aware; no direct mapping is claimed yet. |
| 0.97 | Multiple reload, projectile, and region-related nodes were added in versioned changes. | Confirmed | Inventory rows must retain source version ranges. |
| 0.97.18 | Ammo_Name_Check and related reload/API changes were documented. | Confirmed | Ammo mapping requires version-specific fixtures and validation. |

The version history is not a complete schema. It identifies version boundaries that the inventory must preserve.

## Initial field and module inventory

| Source path or area | Type / accepted values | Meaning | Source evidence | AFS mapping status | Validation / limitation |
| --- | --- | --- | --- | --- | --- |
| Weapon key/name | Unknown | Weapon identity used by CrackShot commands and permissions is described by the public guide. | Confirmed from public guide extract | Requires user input | AFS FirearmId has stricter lowercase identifier rules; normalization must not be silent. |
| Item_Information | Module; complete field types not inventoried | Base item identity and display information. | Confirmed module name in public documentation | Transformed | Exact item, name, lore, durability, and data-value semantics remain Unknown by source version. |
| Shooting | Module; node types vary | Trigger and shooting behavior. | Confirmed module and versioned node references | Transformed | Fire-rate and trigger semantics are not equivalent to a single AFS field. |
| Fully_Automatic | Node with documented shots-per-minute range in 0.98 | Automatic fire rate. | Confirmed in 0.98 release history | Transformed | Conversion to fireRatePerSecond requires unit conversion and precedence rules. |
| Ammo | Module; exact schema not yet catalogued | Ammunition matching and consumption. | Confirmed module and versioned node references | Requires user input | AFS ammunition schema is not implemented; no conversion is performed. |
| Reload / Reloading | Module names and versioned reload nodes | Reload timing and consumption. | Confirmed in version history | Requires user input | Reload state and cancellation are outside the current AFS model. |
| Projectile | Module; exact field schema not yet catalogued | Projectile type and movement. | Confirmed module area in public documentation | Unknown | Projectile behavior needs a field-level source inventory and fixtures. |
| Explosions | Module with damage/effect-related nodes | Explosion and damage behavior. | Confirmed module and versioned node references | Unsupported | No AFS explosion or damage contract exists yet. |
| Abilities, Particles, Fireworks | Modules with versioned nodes | Secondary effects and presentation. | Confirmed module/node references | Unsupported | Player-facing effects require separate AFS design and localization boundaries. |
| Region_Check | Module/node area | Region restrictions and projectile checks. | Confirmed in version history | Unsupported | Region-plugin integration is not part of this inventory's converter scope. |
| Extras.Run_Command | Command execution node | Runs commands during a weapon action. | Confirmed in 0.98 release history | Unsupported | Arbitrary source command execution needs an explicit security and permission design. |
| Unknown keys | Any unlisted path | Behavior not established by the reviewed sources. | Unknown | Unknown | Preserve in a future migration report; never silently discard. |

This table is an initial inventory, not a complete field catalogue. Confirmed only confirms the source statement or module existence, not every accepted value or runtime edge case.

## Field-level evidence catalog

The following records are an intentionally small, incomplete field-level catalog. They are based on public example files whose exact CrackShot release is not identified in a way that AFS can verify, so every record keeps the source version scope **Unknown**. The public 0.98.12 candidate listed in the source status document is planning input only and must not be inherited by these records. The observed field shapes are research evidence, not evidence for the 0.98.12 schema or a compatibility fixture. An explicit CrackShot version scope requires an authoritative release-pinned source or an authorized version-specific fixture.

### `Item_Information.Item_Type`

- **Type and accepted values:** Numeric item-type value observed in the public example; the complete accepted range is Unknown.
- **Meaning:** Item identity for the weapon's base item; version-specific semantics are not established.
- **Source reference:** [public CrackShot example](https://github.com/no-lex/crackshot/blob/master/mg5/newweapons.yml) and [CrackShot Complete Guide](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the observed example shape.
- **AFS equivalent:** None identified.
- **Conversion status:** Requires user input.
- **Validation:** Not defined without an exact source version and item semantics.
- **Fixture status:** Missing; the public file is referenced, not copied, and its license/use conditions are not adopted as an AFS fixture.
- **Limitations:** Legacy item identity and modern material semantics may not be equivalent.
- **Behavioral gaps:** Display name, lore, durability, data values, and item metadata are not represented.

### `Shooting.Projectile_Type`

- **Type and accepted values:** String projectile token observed as `snowball`; the complete accepted set is Unknown.
- **Meaning:** Projectile type selected by the source weapon.
- **Source reference:** [public CrackShot example](https://github.com/no-lex/crackshot/blob/master/mg5/newweapons.yml) and [CrackShot Complete Guide](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the observed example shape.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** The value set and runtime behavior require version-specific documentation or an authorized fixture.
- **Fixture status:** Missing.
- **Limitations:** A source projectile token may include legacy or server-specific behavior not represented by an AFS field.
- **Behavioral gaps:** Projectile subtype, speed, spread, hit behavior, and effects are not mapped.

### `Fully_Automatic.Enable`

- **Type and accepted values:** Boolean toggle observed as `true`/`false`.
- **Meaning:** Enables the source's fully automatic firing module according to the public documentation.
- **Source reference:** [public CrackShot example](https://github.com/no-lex/crackshot/blob/master/mg5/newweapons.yml) and [CrackShot Complete Guide](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the observed example shape.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Precedence with burstfire, delay, and trigger settings is not established for a selected version.
- **Fixture status:** Missing.
- **Limitations:** A boolean toggle alone does not establish firing cadence or input behavior.
- **Behavioral gaps:** Trigger handling, delay rules, and interaction with other shooting modules remain unverified.

### `Fully_Automatic.Fire_Rate`

- **Type and accepted values:** Numeric value observed as `3`; units and accepted range are Unknown for the selected source version.
- **Meaning:** A source firing-rate setting associated with the fully automatic module.
- **Source reference:** [public CrackShot example](https://github.com/no-lex/crackshot/blob/master/mg5/newweapons.yml) and [CrackShot Complete Guide](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the observed example shape; units are Unknown.
- **AFS equivalent:** Candidate only; no mapping is selected.
- **Conversion status:** Requires user input.
- **Validation:** Do not convert until units, precedence, and version behavior are verified.
- **Fixture status:** Missing.
- **Limitations:** A numeric value cannot safely be treated as AFS `fireRatePerSecond` without unit evidence.
- **Behavioral gaps:** Cooldown, delay, burst, and server tick behavior are not represented.

### `Reload.Reload_Duration`

- **Type and accepted values:** Integer value observed as `15`; unit and accepted range are Unknown.
- **Meaning:** A source reload-duration setting.
- **Source reference:** [public CrackShot example](https://github.com/no-lex/crackshot/blob/master/mg5/newweapons.yml) and [CrackShot Complete Guide](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the observed example shape; unit semantics are Unknown.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Requires a version-specific definition of duration units and reload state transitions.
- **Fixture status:** Missing.
- **Limitations:** AFS reload behavior is not implemented.
- **Behavioral gaps:** Ammo consumption, cancellation, sounds, and player state are not represented.

These records do not change the compatibility matrix into a Supported claim. They are field-level research records with incomplete denominator and missing fixture coverage.

## Candidate mapping rules

No converter is implemented. These are design candidates only:

1. Preserve the original source file and write conversion output to an explicit destination.
2. Treat the top-level weapon key as a candidate source identifier, then validate any normalized AFS FirearmId.
3. Convert only fields with a source version, key path, accepted values, and defined AFS target.
4. Report transformed and approximate values separately from direct mappings.
5. Report every unknown or unsupported source key rather than dropping it.
6. Keep source command execution unsupported until AFS defines a safe, permission-aware equivalent.
7. Do not describe a converted configuration as complete while any required field remains Unknown, Approximate, Unsupported, or Requires user input.

## Missing evidence and fixture request

No user-provided or synthetic CrackShot fixture is committed by this issue.

A later converter test plan needs authorized, sanitized fixtures containing:

- One minimal firearm with Item_Information and basic shooting behavior.
- One automatic or burst firearm with its fire-rate configuration.
- Ammunition and reload settings, including a reload edge case.
- Projectile, hit, effect, and sound settings where the source version documents them.
- One advanced configuration using attachments, explosives, or region restrictions.
- The exact CrackShot version or version range for each fixture.

Before any fixture is committed, its owner must remove server names, addresses, usernames, tokens, and unrelated private configuration, confirm sharing permission, and identify whether it is synthetic, public, or user-provided.

## Open questions

- Which exact CrackShot versions should AFS inventory first?
- Which documented nodes are stable across 0.98.x releases?
- What are the accepted types and defaults for every module node?
- Which settings depend on Bukkit/Spigot API behavior rather than configuration alone?
- What source fixture covers item data, ammo, reload, projectile, and effects together?
- Which fields can map to a future AFS schema without arbitrary command execution or loss of safety information?

Until these questions are answered, CrackShot conversion remains unimplemented and unsupported.
