# WeaponMechanics Configuration Schema Inventory

Status: research-only; no WeaponMechanics converter is implemented.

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

## Field-level evidence catalog

The following records are a small, incomplete, unpinned catalog from the public WeaponMechanics documentation. Because the reviewed pages are not tied to one exact source release, their source version scope remains **Unknown**. These records are research evidence only and do not establish AFS compatibility. They are distinct from the commit-pinned v4.3.1 field-presence records below.

### Root weapon title

- **Key path:** Root mapping key.
- **Type and accepted values:** String using letters, digits, and underscores according to the public guide; the complete historical rule set is not independently versioned here.
- **Meaning:** Unique weapon identity and command target; file name is not the identity.
- **Source reference:** [Weapon Modules](https://cjcrafter.gitbook.io/weaponmechanics/weapon-modules).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** Candidate `FirearmId`, pending explicit normalization policy.
- **Conversion status:** Requires user input.
- **Validation:** Preserve the original title and reject or request approval for case or unsupported-character normalization.
- **Fixture status:** Missing; no third-party configuration is copied.
- **Limitations:** Source version and real-world title edge cases are Unknown.
- **Behavioral gaps:** Command, permission, and display-name behavior are not represented by `FirearmId`.

### `Reload.Magazine_Size`

- **Type and accepted values:** Integer amount; the public documentation describes it as the maximum loaded ammunition.
- **Meaning:** Maximum ammunition loaded into the weapon.
- **Source reference:** [WeaponMechanics Reload](https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/weapon-modules/reload/README.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** None identified; current AFS firearm capacity is not an ammunition schema.
- **Conversion status:** Requires user input.
- **Validation:** Exact defaults, bounds, and interaction with Ammo require a selected source version and fixture.
- **Fixture status:** Missing.
- **Limitations:** A numeric magazine size alone does not define ammo identity or reload state.
- **Behavioral gaps:** Ammo consumption, inventory integration, and reload cancellation are not represented.

### `Reload.Ammo_Per_Reload`

- **Type and accepted values:** Integer amount; the public documentation states that it can load bullets individually and otherwise defaults to magazine size.
- **Meaning:** Amount loaded during a reload operation.
- **Source reference:** [WeaponMechanics Reload](https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/weapon-modules/reload/README.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Defaulting and partial-reload behavior require version-specific verification.
- **Fixture status:** Missing.
- **Limitations:** AFS does not define per-reload ammunition behavior.
- **Behavioral gaps:** Ammo item type, player inventory effects, and reload timing are not represented.

### `Reload.Reload_Duration`

- **Type and accepted values:** Integer duration in ticks according to the public documentation.
- **Meaning:** Time required to reload the magazine.
- **Source reference:** [WeaponMechanics Reload](https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/weapon-modules/reload/README.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented field meaning.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Tick timing and state-transition behavior require an AFS reload contract and a versioned fixture.
- **Fixture status:** Missing.
- **Limitations:** Documentation evidence does not prove behavior for all historical releases.
- **Behavioral gaps:** Start/finish mechanics, cancellation, and shoot delay are not represented.

### `Reload.Auto_Reload_When_Empty`

- **Type and accepted values:** Boolean; the public documentation states that it defaults to `true`.
- **Meaning:** Whether an empty weapon automatically reloads when the player tries to shoot.
- **Source reference:** [WeaponMechanics Reload](https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/weapon-modules/reload/README.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented default and meaning.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Default and interaction with trigger/ammunition settings require version-specific tests.
- **Fixture status:** Missing.
- **Limitations:** AFS has no reload or empty-magazine runtime behavior.
- **Behavioral gaps:** Player input, ammo availability, and reload failure behavior are not represented.

### `Reload.Unload_Ammo_On_Reload`

- **Type and accepted values:** Boolean according to the documented field shape; the complete accepted/default behavior remains version-scoped Unknown.
- **Meaning:** Whether remaining ammunition is unloaded when reloading.
- **Source reference:** [WeaponMechanics Reload](https://github.com/WeaponMechanics/WeaponMechanicsWiki/blob/master/weapon-modules/reload/README.md).
- **Retrieval date:** 2026-12-27.
- **Evidence status:** Confirmed for the documented field meaning.
- **AFS equivalent:** None identified.
- **Conversion status:** Unknown.
- **Validation:** Requires fixture-backed verification of remaining-ammo and Ammo-module behavior.
- **Fixture status:** Missing.
- **Limitations:** Documentation alone does not establish lossless conversion semantics.
- **Behavioral gaps:** Inventory refund, ammo consumption, and cancellation behavior are not represented.

These records do not change the platform or migration compatibility matrices into Supported claims. The field denominator remains incomplete and fixture coverage remains missing.

## Version-scoped upstream release evidence

The upstream `v4.3.1` release is a confirmed release identity and a planning scope for future field research. Tagged build metadata identifies declared MechanicsCore and PacketEvents dependency versions in the [version catalog](https://github.com/WeaponMechanics/WeaponMechanics/blob/v4.3.1/gradle/libs.versions.toml) and [WeaponMechanics build configuration](https://github.com/WeaponMechanics/WeaponMechanics/blob/v4.3.1/weaponmechanics-build/build.gradle.kts). This is dependency metadata only; it is not runtime validation.

The unpinned documentation records remain version scope **Unknown** because their pages are not pinned to a `v4.3.1` schema. The commit-pinned field-presence records below already have v4.3.1 evidence identity; their values, meanings, runtime behavior, conversion, and completeness still require verification against version-specific evidence or an authorized fixture. A complete v4.3.1 inventory must re-check each key path, accepted value, default, and behavior against those sources.

The release tag and dependency metadata do not establish Java, Minecraft, Paper, MechanicsCore runtime, AFS conversion, or Supported compatibility. No JAR or fixture was downloaded or committed.

## Version-pinned v4.3.1 configuration evidence

The following 35 field-level records complete the canonical evidence metadata for official upstream default configuration examples at the exact [WeaponMechanics v4.3.1 source commit](https://github.com/WeaponMechanics/WeaponMechanics/commit/f9d2c4296e6b8d252ca00657861a7784dbd538f7). Evidence is limited to field-name presence at the pinned source. All records retain Unknown conversion status and Missing fixture status; values, meanings, runtime behavior, and conversion semantics remain unverified.

### AK_47.yml field records

| Granularity | Canonical source key path | Version scope | Source reference | Retrieval date | Evidence status | Type and accepted values | Meaning | AFS equivalent | Conversion status | Validation | Fixture status | Limitations | Behavioral gaps |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| field | `AK_47.Info.Weapon_Item.Type` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Info.Weapon_Item.Name` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Info.Weapon_Item.Lore` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Info.Weapon_Item.Unbreakable` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Info.Weapon_Item.Attributes` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Skin.Default` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Skin.Scope` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Projectile` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Shoot.Trigger` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Shoot.Projectile_Speed` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Shoot.Fully_Automatic_Shots_Per_Second` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Shoot.Spread` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Shoot.Recoil` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Reload.Magazine_Size` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Reload.Reload_Duration` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Damage.Base_Damage` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Damage.Armor_Damage` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Damage.Dropoff` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Scope.Zoom_Amount` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `AK_47.Firearm_Action.Type` | v4.3.1 | [weapons/assault_rifles/AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |

### Default_Projectiles.yml field records

| Granularity | Canonical source key path | Version scope | Source reference | Retrieval date | Evidence status | Type and accepted values | Meaning | AFS equivalent | Conversion status | Validation | Fixture status | Limitations | Behavioral gaps |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| field | `assault_rifle_projectile.Projectile_Settings.Type` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Projectile_Settings.Minimum.Speed` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Projectile_Settings.Gravity` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Projectile_Settings.Drag.Base` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Projectile_Settings.Drag.In_Water` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Projectile_Settings.Drag.When_Raining_Or_Snowing` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Maximum_Through_Amount` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Blocks.Default_Speed_Multiplier` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Blocks.Whitelist` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Blocks.List` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Entities.Allow_Any` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `assault_rifle_projectile.Through.Entities.Default_Speed_Multiplier` | v4.3.1 | [projectiles/Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |

### Default_Ammos.yml field records

| Granularity | Canonical source key path | Version scope | Source reference | Retrieval date | Evidence status | Type and accepted values | Meaning | AFS equivalent | Conversion status | Validation | Fixture status | Limitations | Behavioral gaps |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| field | `Rocket.Item_Ammo.Bullet_Item.Type` | v4.3.1 | [ammos/Default_Ammos.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/ammos/Default_Ammos.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `Rocket.Item_Ammo.Bullet_Item.Name` | v4.3.1 | [ammos/Default_Ammos.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/ammos/Default_Ammos.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |
| field | `Rocket.Item_Ammo.Bullet_Item.Lore` | v4.3.1 | [ammos/Default_Ammos.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/ammos/Default_Ammos.yml) | 2026-12-27 | Confirmed for field-name presence only | Unknown | Unknown | None identified | Unknown | Source key path presence only; values not verified | missing | Official upstream default example; full schema not established | Unknown; runtime behavior not evaluated |

These canonical records have version scope **v4.3.1** because the source references are commit-pinned. They do not change the broader unpinned field catalog's Unknown version scope, the migration matrix's Unknown/Not established/Not started states, or the absence of runtime compatibility evidence. No source file contents, JARs, or private fixtures are copied into this repository.

## Version and platform notes

The reviewed public release page identifies a current listing of WeaponMechanics 4.3.1 and states platform/version requirements on that page. Those statements are time-sensitive source claims, not AFS support decisions.

For AFS migration purposes:

- The 35 field-presence records are scoped to v4.3.1 by their pinned source references, but the exact add-on versions and fixture-backed compatibility target remain Unknown until a target fixture set is selected.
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
