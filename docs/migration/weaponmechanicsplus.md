# WeaponMechanicsPlus Configuration Schema Inventory

Status: research-only; no WeaponMechanicsPlus converter is implemented.

Fixture intake is governed by the [migration fixture request and review checklist](fixture-request.md) and [fixture intake template](fixture-intake-template.md).

## Evidence policy

This inventory separates source evidence from AFS design assumptions.

- **Confirmed**: stated by a cited public source.
- **Inferred**: a constrained interpretation of multiple confirmed statements.
- **User-provided**: supplied by an authorized user fixture or explanation.
- **Unknown**: not established by the sources reviewed.
- **Unsupported**: intentionally not converted by the current AFS scope.

Source review date: 2026-12-27.

### Sources

| Source | Type | License or use note | Retrieval status |
| --- | --- | --- | --- |
| https://cjcrafter.gitbook.io/weaponmechanicsplus | Public WMP documentation | Public documentation; no source, code, or assets copied. | Reviewed |
| https://github.com/WeaponMechanics/WeaponMechanicsPlusWiki/blob/master/firemode.md | Public project wiki page | Public documentation; firemode relationships are recorded as evidence only. | Reviewed |
| https://cjcrafter.gitbook.io/weaponmechanicsplus/modifiers | Public WMP modifier documentation | Public documentation; modifier syntax is not treated as an AFS schema. | Reviewed |
| https://www.pluginify.org/resources/weaponmechanicsplus-guns-in-minecraft.14/ | Public commercial release page | The page identifies the product as All Rights Reserved. It is a time-sensitive source, not permission to copy assets. | Reviewed |

No WMP JAR, resource pack, source, or asset was downloaded or inspected.

## Dependency and configuration placement

The WMP documentation states that WMP is an add-on to WeaponMechanics and that installation also requires MechanicsCore. ArmorMechanics is listed as optional for the weapon-focused use case.

The public guide states that WMP does not use a separate general configuration tree for all features. Instead:

- Attachment definitions are generated under the WeaponMechanics attachments folder.
- Placeholder definitions are generated under the WeaponMechanics placeholders folder.
- Features such as Fire_Mode are placed directly in individual weapon configurations.

This means a future migration input must include the base WeaponMechanics configuration and the WMP-related folders together. A WMP-only file is not a complete weapon fixture.

## Attachment and modifier observations

WMP documentation describes attachments as objects that modify weapon behavior. The modifier documentation describes numeric operations such as ADD, MULTIPLY, and SET, with separate integer and decimal forms. Modifier areas include damage, shooting, projectile, reload, scope, and explosion behavior.

These are source observations. They do not imply that AFS currently supports dynamic mutation of firearm definitions, item attachments, or player-held state.

## Fire_Mode observations

The public Fire_Mode page describes firemodes as switching the held weapon to another configured weapon. A firemode order is represented as a list of entries that point to weapon titles. The documented relationship can also include:

- An identifier used for ammo sharing.
- An attachment required for a specific mode.
- A trigger and mechanics used when switching.
- A circular or ordered sequence of weapons.

The documentation warns that one weapon should not be placed in multiple Fire_Mode sections. This creates a graph-like relationship among several base weapon definitions rather than a single scalar firing-mode field.

## Version evidence

The public [WeaponMechanicsPlus distribution listing](https://www.spigotmc.org/resources/weaponmechanicsplus-guns-in-minecraft-1-21-4.113789/) exposes 2.0.2 as a planning candidate, but the listing is inactive or unavailable and does not verify an exact artifact, a release-pinned schema, or runtime compatibility.

The [Pluginify product page](https://www.pluginify.org/resources/weaponmechanicsplus-guns-in-minecraft.14/) separately reports a 2.3.2 firemode hotfix and a 1.21.11 support entry. These are time-sensitive product-page claims, not release-pinned evidence, and they do not establish an exact artifact, schema, WeaponMechanics/MechanicsCore pairing, AFS support, runtime behavior, or fixture coverage.

The existing WMP field and feature records remain version scope **Unknown**. Neither the 2.0.2 candidate nor the 2.3.2/1.21.11 product-page claims may be inherited by those records without release-pinned WMP, WeaponMechanics, and MechanicsCore evidence or an authorized paired fixture. Dependency pairing, licensing and use permission, Java, Minecraft, Paper, and runtime behavior remain unresolved.

## Initial field and feature inventory

| Source path or area | Meaning | Source evidence | AFS mapping status | Limitation |
| --- | --- | --- | --- | --- |
| WMP dependency | Requires WeaponMechanics and MechanicsCore; ArmorMechanics may be optional. | Confirmed in public WMP guide. | Requires user input | Exact version pairing must be recorded per fixture. |
| attachments folder | External attachment definitions under the WeaponMechanics folder. | Confirmed in public WMP guide. | Requires user input | AFS has no attachment schema or generated-folder contract. |
| placeholders folder | External placeholder definitions under the WeaponMechanics folder. | Confirmed in public WMP guide. | Unsupported | AFS localization and placeholder systems are separate designs. |
| Attachment | Adds modifiers and behavior to a weapon or armor item. | Confirmed in public WMP documentation. | Unsupported | Item state, permissions, crafting, and attachment ownership are not modeled by AFS. |
| Modifier | Adds, multiplies, or sets integer/decimal values. | Confirmed in modifier documentation. | Transformed candidate | Safe application order and target AFS fields are not defined. |
| Damage_Modifier | Changes damage behavior for an attachment. | Confirmed module area. | Unsupported | AFS damage rules are not implemented. |
| Shoot_Modifier | Changes shooting behavior. | Confirmed module area. | Unknown | Fire-rate, spread, and trigger semantics need field-level evidence. |
| Projectile_Modifier | Changes projectile properties. | Confirmed module area. | Unsupported | AFS projectile schema is not implemented. |
| Reload_Modifier | Changes reload behavior. | Confirmed module area. | Requires user input | AFS reload state and ammunition schema are not implemented. |
| Scope_Modifier | Changes scope behavior. | Confirmed module area. | Unsupported | AFS player-state and scope behavior are not implemented. |
| Explosion_Modifier | Changes explosion behavior. | Confirmed module area. | Unsupported | No AFS explosion contract exists. |
| Fire_Mode.Trigger | Trigger used to switch to the next firemode. | Confirmed in Fire_Mode documentation. | Unknown | AFS input/action model is not defined. |
| Fire_Mode.Mechanics | Mechanics played during a switch. | Confirmed in Fire_Mode documentation. | Unsupported | No safe, source-independent mechanics mapping exists. |
| Fire_Mode.Order | Ordered weapon titles, optional ammo identifier, and optional attachment requirement. | Confirmed in Fire_Mode documentation. | Transformed candidate | Requires graph validation, item-state handling, and explicit ammo semantics. |
| Fire_Mode weapon links | Multiple weapon definitions form a sequence or circular list. | Confirmed in Fire_Mode documentation. | Unsupported | AFS currently has no multi-definition firemode graph. |
| Placeholder values | Custom placeholders and formats. | Confirmed feature area in public WMP documentation. | Unsupported | AFS placeholder and localization contracts are not implemented. |
| Resource-pack behavior | WMP and related plugins may provide or generate item presentation assets. | Confirmed as a product feature area. | Unsupported | No third-party assets may be copied without permission and license review. |
| Unknown keys | Any unlisted WMP field or folder entry. | Unknown | Unknown | Future reports must preserve unknown inputs rather than silently dropping them. |

This table is an initial inventory, not complete field coverage. Confirmed identifies a documented feature or relationship, not every accepted value, default, or version-specific interaction.

## Field-level evidence catalog

The following records keep WeaponMechanicsPlus evidence separate from the base WeaponMechanics catalog. The public pages reviewed here do not establish one exact WMP, WeaponMechanics, or MechanicsCore release pairing, so the source version scope remains **Unknown**. These are research records, not runtime compatibility or converter coverage.

### `plugins/WeaponMechanics/attachments`

- **Type and accepted values:** External configuration directory; the complete attachment schema is Unknown.
- **Meaning:** Location where WMP attachment definitions are generated according to the public guide.
- **Source reference:** [WeaponMechanicsPlus home](https://cjcrafter.gitbook.io/weaponmechanicsplus).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** None identified.
- **Conversion status:** Requires user input.
- **Validation:** A future fixture must provide the base WeaponMechanics configuration and the referenced attachment definitions together.
- **Fixture status:** Missing.
- **Limitations:** Folder layout and attachment schema may vary by dependency release.
- **Behavioral gaps:** Attachment ownership, crafting, permissions, and held-item state are not represented by AFS.

### `plugins/WeaponMechanics/placeholders`

- **Type and accepted values:** External configuration directory; placeholder schema is Unknown.
- **Meaning:** Location for WMP placeholder definitions according to the public guide.
- **Source reference:** [WeaponMechanicsPlus home](https://cjcrafter.gitbook.io/weaponmechanicsplus).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** None identified.
- **Conversion status:** Unsupported.
- **Validation:** Do not interpret placeholder names as AFS localization keys without a separate contract.
- **Fixture status:** Missing.
- **Limitations:** Placeholder expansion and dependency behavior are version-specific and unverified.
- **Behavioral gaps:** AFS placeholder and localization systems are not implemented.

### `Firemode` in an individual weapon configuration

- **Type and accepted values:** Weapon configuration section; exact field schema is documented separately and version scope remains Unknown.
- **Meaning:** WMP firemode configuration is placed directly in a weapon config rather than in a separate WMP general config.
- **Source reference:** [WeaponMechanicsPlus home](https://cjcrafter.gitbook.io/weaponmechanicsplus) and [WeaponMechanics weapon modules](https://cjcrafter.gitbook.io/weaponmechanics/weapon-modules).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** A future parser must associate the section with the base weapon identity and dependency versions.
- **Fixture status:** Missing.
- **Limitations:** The section cannot be interpreted independently of WeaponMechanics configuration.
- **Behavioral gaps:** AFS has no firemode graph or input/action contract.

### `Fire_Mode.Order`

- **Type and accepted values:** Ordered weapon-title relationship with optional identifiers or attachment requirements as documented; exact syntax is version-scoped Unknown.
- **Meaning:** Sequence or circular relationship among weapon definitions used for firemode switching.
- **Source reference:** [WeaponMechanicsPlus Fire_Mode documentation](https://github.com/WeaponMechanics/WeaponMechanicsPlusWiki/blob/master/firemode.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented relationship.
- **AFS equivalent:** None identified.
- **Conversion status:** Requires user input.
- **Validation:** Require graph validation, referenced-weapon existence checks, and explicit handling of cycles before any conversion.
- **Fixture status:** Missing.
- **Limitations:** Documentation does not establish how every invalid graph is rejected or corrected.
- **Behavioral gaps:** AFS has no multi-definition firemode graph, shared-ammo identifier, or attachment gate.

### `Fire_Mode.Trigger`

- **Type and accepted values:** Trigger configuration; exact accepted values and defaults are Unknown.
- **Meaning:** Input used to switch to another firemode.
- **Source reference:** [WeaponMechanicsPlus Fire_Mode documentation](https://github.com/WeaponMechanics/WeaponMechanicsPlusWiki/blob/master/firemode.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented concept.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Needs version-specific accepted values and input precedence.
- **Fixture status:** Missing.
- **Limitations:** A trigger name cannot establish Paper event or player-state behavior.
- **Behavioral gaps:** AFS input handling and firemode transitions are not implemented.

### `Modifier.Damage_Modifier` and `Modifier.Reload_Modifier`

- **Type and accepted values:** Modifier areas using documented integer/decimal operations such as `ADD`, `MULTIPLY`, and `SET`; exact target fields remain Unknown.
- **Meaning:** Attachment-driven changes to damage or reload behavior.
- **Source reference:** [WeaponMechanicsPlus Modifiers](https://cjcrafter.gitbook.io/weaponmechanicsplus/modifiers).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented operation vocabulary and modifier areas.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Operation type, numeric domain, application order, and target field must be verified per release.
- **Fixture status:** Missing.
- **Limitations:** AFS has no attachment mutation, damage, or reload schema.
- **Behavioral gaps:** Stacking, permissions, lifecycle, and runtime application order are not represented.

These records do not change any platform or migration matrix into Supported claims. WMP evidence remains version-uncertain and fixture-missing.

## Version and platform notes

The reviewed public commercial page lists recent WMP versions and platform updates, including a 2.3.2 firemode hotfix and a 1.21.11 support entry. These statements are time-sensitive product-page claims, not AFS support decisions.

For AFS migration purposes:

- The exact WMP, WeaponMechanics, and MechanicsCore versions remain Unknown until a target fixture set is selected.
- AFS does not declare WMP, Minecraft, Paper, Java, or Folia compatibility from this document.
- Historical WMP configurations must not be treated as equivalent to current configurations without version-specific evidence.
- The commercial page's All Rights Reserved notice means that product content and assets must not be copied into AFS.

## Candidate mapping rules

No converter is implemented. These are design candidates only:

1. Treat WeaponMechanics base configuration, WMP folders, and referenced attachments as a linked input set.
2. Validate every referenced weapon title and attachment name before generating a report.
3. Model Fire_Mode relationships as a validated graph rather than flattening them into a single field.
4. Preserve the documented distinction between an ammo-sharing identifier and an actual Ammo configuration.
5. Apply modifier operations only after the target AFS field and operation order are explicitly defined.
6. Report unsupported mechanics, placeholders, resource-pack references, and unknown keys separately.
7. Never copy WMP code, resource packs, sounds, models, or configuration templates without a separate permission and licensing review.

## Missing evidence and fixture request

No user-provided or synthetic WMP fixture is committed by this issue.

A future converter test plan needs authorized, sanitized paired fixtures containing:

- Base WeaponMechanics weapon configurations.
- Matching WMP attachment and placeholder folders.
- One weapon with numeric attachment modifiers.
- One weapon with Fire_Mode order, shared ammo identifier, and attachment requirement.
- One weapon with a reload, scope, projectile, or damage modifier.
- One configuration containing an unknown attachment or placeholder key.
- Exact WMP, WeaponMechanics, and MechanicsCore versions.
- Any optional ArmorMechanics dependency used by the fixture.

Before any fixture is committed, its owner must remove server names, addresses, usernames, tokens, and unrelated private configuration, confirm sharing permission, and identify whether it is synthetic, public, or user-provided.

## Open questions

- Which WMP release and dependency versions should AFS inventory first?
- Which modifier operations and application order are stable across releases?
- How are attachment permissions, crafting, and item identity represented in real fixtures?
- Which Fire_Mode graph errors are rejected by WMP, and which are silently corrected?
- How should placeholders be separated from player-facing localized messages?
- Which WMP features can map safely to a future AFS schema without copying assets or executing source mechanics?

Until these questions are answered, WeaponMechanicsPlus conversion remains unimplemented and unsupported.
