# WeaponMechanics Configuration Schema Inventory

Status: research-only; no WeaponMechanics converter is implemented.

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
| https://github.com/WeaponMechanics/WeaponMechanicsWiki | Public project wiki repository | Public repository; source terms must be reviewed before copying any content. AFS copies no source or assets. | Reviewed |
| https://cjcrafter.gitbook.io/weaponmechanics/weapon-modules | Public project documentation | Public documentation; module statements are evidence, not an AFS support declaration. | Reviewed |
| https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/developer-api/README.md | Public developer documentation | Public documentation; runtime architecture is recorded only as a migration limitation. | Reviewed |
| https://www.spigotmc.org/resources/weaponmechanics-guns-in-minecraft.99913/ | Public release/resource page | Version and platform claims are time-sensitive and are not copied into the AFS support matrix. | Reviewed |

The source-plugin JAR was not downloaded, decompiled, or inspected.

## Weapon identity and file behavior

The Weapon Modules guide states that each weapon has a unique weapon title at the root of its configuration. It gives AK_47 as an example and states that the file name is ignored; matching the file name to the weapon title is only a recommendation.

The guide also states that weapon titles and configuration options should use letters, digits, and underscores, without periods or dashes. The current AFS FirearmId uses lowercase letters, digits, and underscores, so case normalization or invalid-character handling requires an explicit migration rule and must not be silent.

## Required and optional modules

The public guide states that Info and Shoot are the only required modules. It lists these module areas:

- Info
- Shoot, including Spread, Recoil, and Scope
- Reload, including Ammo
- Skin
- Projectile
- Explosion
- Damage
- Firearm_Action
- Melee
- Firemode, requiring WeaponMechanicsPlus
- Cosmetics and Trails, requiring WeaponMechanicsCosmetics

The list is a source inventory, not a complete field schema. Accepted values, defaults, version differences, and cross-module precedence must be recorded per field before conversion.

## Configuration and runtime observations

The developer documentation states that WeaponMechanics uses a flattened Map-like configuration representation and serializers that validate user errors. It also describes fake, ray-traced projectiles rather than normal Minecraft projectile entities.

These statements matter for migration limits:

- A YAML key path may not map one-to-one to a runtime entity.
- Projectile, hit, damage, and timing behavior must not be inferred only from names.
- A future converter needs field-level source evidence and output validation.
- AFS currently has no equivalent projectile or damage schema.

## Initial field and module inventory

| Source path or area | Meaning | Source evidence | AFS mapping status | Limitation |
| --- | --- | --- | --- | --- |
| Root weapon title | Unique weapon identity and command target. | Confirmed in Weapon Modules guide. | Requires user input | AFS FirearmId rejects uppercase and unsupported characters; normalization needs a documented policy. |
| File name | Not used as the weapon identity according to the guide. | Confirmed in Weapon Modules guide. | Direct metadata only | A converter must use the root title, not infer identity from the file name. |
| Info | Required base weapon information. | Confirmed in Weapon Modules guide. | Transformed candidate | Exact item, display, and durability mappings require field-level inventory. |
| Shoot | Required shooting behavior. | Confirmed in Weapon Modules guide. | Transformed candidate | Trigger, projectile speed, fire rate, and action semantics do not map to one current AFS field. |
| Shoot.Spread | Projectile spread behavior. | Confirmed module area. | Unknown | AFS spread model is not implemented. |
| Shoot.Recoil | Recoil behavior. | Confirmed module area. | Unknown | AFS recoil model is not implemented. |
| Scope | Zoom/scoping behavior. | Confirmed module area. | Unsupported | Paper item and player-state behavior are outside current scope. |
| Reload and Ammo | Reload and ammunition behavior. | Confirmed module areas. | Requires user input | AFS ammunition and reload schemas are not implemented. |
| Projectile | Projectile simulation and behavior. | Confirmed module area; fake projectile architecture documented. | Unsupported | AFS hit detection and projectile contract do not exist. |
| Explosion and Damage | Explosion and damage rules. | Confirmed module areas. | Unsupported | AFS has no equivalent damage/explosion schema. |
| Firearm_Action | Firearm action behavior such as bolt, pump, or lever. | Confirmed module area. | Unknown | Requires versioned examples and a core action model. |
| Melee | Melee behavior. | Confirmed module area. | Unsupported | No AFS melee contract exists. |
| Skin | Weapon appearance and item/resource-pack behavior. | Confirmed module area. | Unsupported | No resource-pack or skin schema is defined for AFS. |
| Firemode | Firing modes; guide states it requires WeaponMechanicsPlus. | Confirmed in module list. | Requires user input | Add-on dependency and field schema must be inventoried separately. |
| Cosmetics and Trails | Cosmetic effects; guide states Cosmetics requires an add-on. | Confirmed in module list. | Unsupported | Add-on data and third-party assets are outside this issue. |
| Unknown keys | Any path not in the reviewed inventory. | Unknown | Unknown | Future reports must preserve unknown keys rather than silently dropping them. |

This table is an initial inventory, not complete field coverage. Confirmed identifies a documented module or behavior, not every accepted value or runtime edge case.

## Version and platform notes

The reviewed public release page identifies a current listing of WeaponMechanics 4.3.1 and states platform/version requirements on that page. Those statements are time-sensitive source claims, not AFS support decisions.

For AFS migration purposes:

- The source version and exact add-on versions remain Unknown until a target fixture set is selected.
- AFS does not declare WeaponMechanics, Minecraft, Paper, or Java compatibility from this document.
- The public documentation's current platform claims must be rechecked when a converter target is chosen.
- Historical configurations must not be treated as equivalent to the current release without version-specific evidence.

## Candidate mapping rules

No converter is implemented. These are design candidates only:

1. Identify each weapon by its root title and preserve the original source file separately.
2. Validate any normalized AFS FirearmId and report the original title.
3. Require Info and Shoot evidence before claiming a firearm definition is usable.
4. Convert only fields with a source version, key path, accepted values, and defined AFS target.
5. Report transformed, approximate, unsupported, and unknown fields separately.
6. Preserve unknown keys in a future migration report.
7. Do not infer projectile or damage behavior from a module name alone.
8. Keep WeaponMechanicsPlus and WeaponMechanicsCosmetics data separate from the base WeaponMechanics inventory.

## Missing evidence and fixture request

No user-provided or synthetic WeaponMechanics fixture is committed by this issue.

A future converter test plan needs authorized, sanitized fixtures containing:

- One minimal weapon with Info and Shoot.
- One weapon with Spread, Recoil, and Scope.
- One weapon with Reload and Ammo.
- One weapon with Projectile, Damage, and Explosion behavior.
- One weapon with Firearm_Action or Melee behavior.
- One configuration containing an unknown key.
- Exact WeaponMechanics version and any add-on versions for every fixture.
- The original file name and root weapon title to verify identity rules.

Before any fixture is committed, its owner must remove server names, addresses, usernames, tokens, and unrelated private configuration, confirm sharing permission, and identify whether it is synthetic, public, or user-provided.

## Open questions

- Which WeaponMechanics release and add-on versions should AFS inventory first?
- Which fields are stable across the 4.x configuration versions?
- How are defaults and serializer coercions represented in real files?
- Which modules require source-plugin runtime behavior that cannot be represented in AFS configuration?
- What is the minimum safe mapping for Info and Shoot before ammunition and projectile systems exist?
- Which unknown-key and output-validation behavior should the future migration API require?

Until these questions are answered, WeaponMechanics conversion remains unimplemented and unsupported.
