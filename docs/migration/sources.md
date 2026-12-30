# Source Plugin Research Status

Research snapshot: 2026-12-27.

This document records public-source evidence only. It is not a compatibility promise and does not replace version-specific configuration fixtures.

## Evidence categories

- **Confirmed**: directly supported by an accessible authoritative source or an executed verification.
- **Inferred**: reasoned from multiple sources but not directly verified.
- **User-provided**: supplied by a user with permission to share it.
- **Unknown**: not sufficiently verified.
- **Unsupported**: intentionally outside the current implementation scope.

A source link confirms that documentation was found. It does not confirm that a setting is supported by AFS or that a conversion is lossless.

## Public version candidates

The following values are planning candidates found in public listings or upstream release history on 2026-12-27. They are not AFS support declarations, compatibility results, or fixture-backed versions. The four source-plugin inventories remain separate.

| Source plugin | Candidate version | Evidence source | Evidence classification | What remains unverified |
| --- | --- | --- | --- | --- |
| CrackShot | 0.98.12 | [public Spigot resource page](https://www.spigotmc.org/resources/crackshot-guns.48301/) | Planning candidate only; the public listing shows a version value, but the candidate is not applied to the field catalog and is not an AFS or Paper verification | Exact artifact identity, release-pinned source schema, Java/Minecraft/Paper behavior, and sanitized fixture |
| CrackShotPlus | 1.108 | [public CrackShotPlus distribution listing](https://www.spigotmc.org/resources/%E2%96%91-crackshotplus-%E2%96%91-1-8-8-1-19-%E2%96%91.430/) | Planning candidate only; the listing displays 1.108, but it does not verify an exact artifact, release-pinned schema, runtime, or AFS compatibility; upstream documentation is archived | Exact release provenance, matching CrackShot version, dependency behavior, platform behavior, licensing/use permission, and paired fixture |
| WeaponMechanics | 4.3.1 | [upstream GitHub releases](https://github.com/WeaponMechanics/WeaponMechanics/releases) | Upstream release evidence | MechanicsCore pairing, exact configuration schema, Java/Minecraft/Paper runtime result, and sanitized fixture |
| WeaponMechanicsPlus | 2.0.2 | [public Spigot resource page](https://www.spigotmc.org/resources/weaponmechanicsplus-guns-in-minecraft-1-21-4.113789/) | Planning candidate only; the listing is inactive or unavailable and is not an exact artifact or AFS verification | Exact artifact provenance, release-pinned schema, WeaponMechanics/MechanicsCore pairing, platform behavior, licensing/use permission, and paired fixture |

A candidate version may guide evidence collection, but it must remain Unknown in compatibility and field inventories until the exact source version, dependency set, permission/licensing status, sanitized fixture, and runtime validation are recorded.

## CrackShot

### Public sources

- [The Complete Guide to CrackShot](https://github.com/Shampaggon/CrackShot/wiki/The-Complete-Guide-to-CrackShot) — authoritative project wiki, retrieved 2026-12-27.
- [CrackShot repository](https://github.com/Shampaggon/CrackShot) — public project repository, retrieved 2026-12-27.

### Confirmed configuration areas

The public guide documents the weapons folder and weapon modules including item information, shooting, ammunition, reloads, firearm actions, scopes and iron sights, explosives, explosions, damage-related behavior, effects, and hit events. It also states that multiple YAML files and multiple weapons per file can be used.

### Version evidence

- Plugin version: **Unknown**. The public CrackShot listing shows 0.98.12 as a planning candidate only; it is not an exact artifact, release-pinned schema, runtime result, or AFS compatibility claim.
- Minecraft/Paper support range for the version to be migrated: **Unknown**.
- The public guide is evidence for documented configuration concepts, not a version-specific schema. The 0.98.12 candidate is not applied to the field-level catalog; those records remain Unknown until an authoritative release-pinned source or an authorized version-specific fixture is available.

### Unknown or unverified

- Version-specific key changes.
- Undocumented defaults and interactions.
- Exact behavior of settings whose meaning is not specified by the public guide.
- AFS equivalents for every documented node.
- Real-world configuration compatibility.

### Fixture requirement

Yes. A minimal sanitized fixture is needed for at least one supported CrackShot version, including a simple firearm, ammunition/reload, projectile or hit behavior, effects, and an advanced configuration.

## CrackShotPlus

### Public sources

- [CrackShotPlus V2 configuration guide](https://github.com/DeeCaaD/CrackShotPlus_V2/wiki/The-complete-guide-to-CrackShotPlus) — upstream GitHub Wiki; the repository is archived, retrieved 2026-12-27.
- [CrackShotPlus distribution page](https://www.spigotmc.org/resources/%E2%96%91-crackshotplus-%E2%96%91-1-8-8-1-19-%E2%96%91.430/) — third-party distribution listing, retrieved 2026-12-27.

### Confirmed configuration areas

The upstream guide documents Attachment, Damage, Explode, Held, Hit Block, Kill, Reload, Scope, Shoot, Skin, and Variables modules. It also confirms that CrackShotPlus extends CrackShot weapons and requires CrackShot.

The distribution listing displays CrackShotPlus version 1.108. This is a planning candidate based only on the listing, not an exact artifact verification, release-pinned schema, or AFS runtime compatibility result.

### Version evidence

- Published listing version: **1.108** — Planning candidate only; the value is taken from the public listing and is not a verified release target.
- AFS-supported CrackShotPlus version range: **Unknown**.
- Current Paper/Minecraft support: **Unknown**.
- Dependency status: CrackShotPlus requires CrackShot; the exact paired release and dependency behavior remain **Unknown**.
- Missing evidence: exact release provenance and an authorized, sanitized paired CrackShot/CrackShotPlus fixture.
- No CrackShotPlus converter is implemented.

### Unknown or unverified

- Differences between the archived upstream guide and later published builds.
- Version-specific module and key changes.
- Resource-pack and model licensing for any user configuration.
- Exact mappings for attachments, skins, visual reload, recoil, trails, and custom effects.
- Real-world configuration compatibility.

### Fixture requirement

Yes. A future fixture must be authorized and sanitized, and should include exact CrackShot and CrackShotPlus release provenance, a base CrackShot weapon, plus CrackShotPlus attachments, scope or zoom, skin, reload, effects, and any custom-resource references that the user is authorized to share.

## WeaponMechanics

### Public sources

- [WeaponMechanics documentation](https://cjcrafter.gitbook.io/weaponmechanics) — first-party documentation, retrieved 2026-12-27.
- [Weapon Modules](https://cjcrafter.gitbook.io/weaponmechanics/weapon-modules) — first-party configuration reference, retrieved 2026-12-27.
- [WeaponMechanics source repository](https://github.com/WeaponMechanics/WeaponMechanics) — public source repository, retrieved 2026-12-27.

### Confirmed configuration areas

The documentation states that Info and Shoot are required modules. It documents modules including Info, Shoot, Spread, Recoil, Scope, Reload, Ammo, Skin, Projectile, Explosion, Damage, Firearm Action, Melee, and optional addon-related modules.

The public developer documentation includes a Maven dependency example using version 4.1.0. This is evidence of a published dependency example, not yet an AFS platform or runtime verification.

### Version evidence

- Public dependency example: **4.1.0** — Confirmed as a documentation value.
- Upstream release candidate: **4.3.1** — Confirmed by the [upstream v4.3.1 release](https://github.com/WeaponMechanics/WeaponMechanics/releases/tag/v4.3.1).
- Tagged build metadata records declared dependency versions in the [v4.3.1 version catalog](https://github.com/WeaponMechanics/WeaponMechanics/blob/v4.3.1/gradle/libs.versions.toml) and [WeaponMechanics build configuration](https://github.com/WeaponMechanics/WeaponMechanics/blob/v4.3.1/weaponmechanics-build/build.gradle.kts). This is dependency evidence only.
- The v4.3.1 field-presence inventory is pinned to commit [f9d2c42](https://github.com/WeaponMechanics/WeaponMechanics/commit/f9d2c4296e6b8d252ca00657861a7784dbd538f7), with bounded records for [AK_47.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/weapons/assault_rifles/AK_47.yml), [Default_Projectiles.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/projectiles/Default_Projectiles.yml), and [Default_Ammos.yml](https://github.com/WeaponMechanics/WeaponMechanics/blob/f9d2c4296e6b8d252ca00657861a7784dbd538f7/weaponmechanics-core/src/main/resources/WeaponMechanics/ammos/Default_Ammos.yml).
- Those 35 field-presence records have version scope **v4.3.1** because their source URLs are commit-pinned. Their conversion status remains **Unknown**, and the broader unpinned field catalog remains version scope **Unknown** until each record has complete version-specific evidence or an authorized fixture.
- AFS-supported WeaponMechanics version range: **Unknown**.
- Java, Minecraft, and Paper support for the target migration version: **Unknown**.
- The v4.3.1 field-presence records do not establish Supported or Compatible status; conversion semantics, runtime behavior, complete schema coverage, and fixture-backed results remain **Unknown**.
- The unpinned documentation field catalog remains version scope **Unknown**; the 35 commit-pinned field-presence records are scoped to **v4.3.1** only for evidence identity.

### Unknown or unverified

- Version-specific schema changes.
- Exact conversion semantics between CrackShot-style settings and WeaponMechanics modules.
- Mechanics scripting behavior required by individual weapons.
- Resource-pack, model, and sound dependencies.
- Real-world configuration compatibility.

### Fixture requirement

Yes. A fixture should include Info, Shoot, Ammo, Reload, Projectile, Damage, Scope or Recoil, and at least one optional or advanced module.

## WeaponMechanicsPlus

### Public sources

- [WeaponMechanicsPlus wiki](https://cjcrafter.gitbook.io/weaponmechanicsplus) — first-party addon documentation, retrieved 2026-12-27.
- [WeaponMechanicsPlus modifiers](https://cjcrafter.gitbook.io/weaponmechanicsplus/modifiers) — first-party addon documentation, retrieved 2026-12-27.
- [WeaponMechanicsPlus product page](https://www.pluginify.org/resources/weaponmechanicsplus-guns-in-minecraft.14/) — public commercial product page, retrieved 2026-12-27; All Rights Reserved and product-page evidence only, not permission to copy assets.

### Confirmed configuration areas

The wiki describes WeaponMechanicsPlus as an addon that provides attachments, modifiers, firemodes, and placeholders. It states that attachments and placeholders use folders under the WeaponMechanics plugin directory, while options such as Firemode are placed in individual weapon configurations.

The modifier documentation describes ADD, MULTIPLY, and SET operations for integer and decimal modifier types.

### Version evidence

- Planning candidate: **2.0.2** — taken from the inactive or unavailable public distribution listing; candidate-only evidence, not an exact artifact, release-pinned schema, or runtime result.
- Separate product-page claims: the [Pluginify page](https://www.pluginify.org/resources/weaponmechanicsplus-guns-in-minecraft.14/) reports a **2.3.2** firemode hotfix and **1.21.11** support entry. These are time-sensitive product-page claims, not release-pinned evidence.
- AFS-supported WeaponMechanicsPlus version range: **Unknown**.
- Java, Minecraft, and Paper support for the target migration version: **Unknown**.
- WeaponMechanics/MechanicsCore pairing, runtime behavior, fixture coverage, and exact artifact provenance remain **Unknown**.
- The product-page claims do not establish AFS support or a field-inventory version scope.
- No WeaponMechanicsPlus converter is implemented.

### Unknown or unverified

- Version-specific attachment and firemode schema changes.
- Interactions with WeaponMechanics versions.
- Exact mappings for modifiers and placeholder behavior.
- Resource-pack and model dependencies.
- Real-world configuration compatibility.

### Fixture requirement

Yes. A fixture should include one WeaponMechanics weapon, attachments, modifiers, firemode settings, and placeholders where applicable.

## Shared research gaps

- No source-plugin configuration fixture has been provided or authorized for repository storage.
- No AFS schema exists yet, so no source field can be marked Direct, Transformed, or Approximate.
- No converter has been implemented.
- No source-plugin JAR has been requested, downloaded, decompiled, or copied.
- No Paper server test has been run.
- No complete field inventory exists yet.
- Version-specific schemas must be tracked separately once evidence or fixtures are available.

## Fixture handling policy

Before a user-provided fixture is committed, it must be minimized and sanitized, with server addresses, usernames, tokens, private paths, and unrelated settings removed. The user must confirm that they are authorized to share it. If permission is unclear, the fixture may be analyzed privately but must not be committed.
