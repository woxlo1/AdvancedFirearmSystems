# CrackShotPlus Configuration Schema Inventory

Status: research-only; no CrackShotPlus converter is implemented.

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
| https://www.spigotmc.org/wiki/the-complete-guide-to-crackshotplus/ | CrackShotPlus guide on SpigotMC | Public documentation; no third-party code or assets copied. | Reviewed |
| https://github-wiki-see.page/m/DeeCaaD/CrackShotPlus_V2/wiki/The-complete-guide-to-CrackShotPlus | Public mirror of the CrackShotPlus V2 wiki | Community-hosted mirror; label as mirror evidence. | Search extract reviewed |
| https://www.spigotmc.org/wiki/crackshotplus-wiki/ | CrackShotPlus wiki landing page | Public index page linking the project wiki. | Reviewed |
| https://www.spigotmc.org/resources/%E2%96%91-crackshotplus-%E2%96%91-1-8-8-1-19-%E2%96%91.430/ | CrackShotPlus distribution listing | Public listing; the displayed 1.108 value is a planning candidate only, not artifact or compatibility evidence. | Reviewed |

No CrackShotPlus JAR was downloaded, decompiled, or inspected.

## Candidate version boundary

The [public CrackShotPlus distribution listing](https://www.spigotmc.org/resources/%E2%96%91-crackshotplus-%E2%96%91-1-8-8-1-19-%E2%96%91.430/) displays version 1.108. This is a planning candidate based only on that listing; it is not an exact artifact verification, release-pinned schema, or runtime compatibility result.

The candidate must not be treated as a verified target without exact release provenance and an authorized paired CrackShot/CrackShotPlus fixture. The field and feature inventory remains `Unknown` where evidence is absent, and Java, Minecraft, Paper, licensing, and runtime support remain unresolved.

## Confirmed dependency and identity behavior

CrackShotPlus is documented as an add-on for CrackShot and requires CrackShot. The CrackShotPlus guide states that CrackShotPlus modules are placed in the CrackShotPlus folder while CrackShot modules remain in the CrackShot folder.

CrackShotPlus does not define a separate weapon catalog in the reviewed guide. Its entries refer to the CrackShot weapon title. Adding a CrackShotPlus entry for a weapon name augments the matching CrackShot weapon.

This relationship is a migration dependency: a CrackShotPlus fixture without its corresponding CrackShot weapon configuration is incomplete.

## Value-type conventions

The public guide documents general input conventions:

- Strings and lists are quoted.
- Doubles use decimal numeric values.
- Integers use whole-number values.
- Booleans use true or false.

These conventions are source documentation observations, not a complete YAML schema. Accepted defaults, aliases, and version-specific coercions remain Unknown.

## Initial module inventory

| Source module or area | Documented purpose | Source evidence | AFS mapping status | Limitation |
| --- | --- | --- | --- | --- |
| Weapon title key | References the CrackShot weapon title. | Confirmed in the public guide. | Requires user input | The source name may not satisfy AFS FirearmId rules; normalization must not be silent. |
| Trails | Adds projectile or energy trails, radius, traversal, color, and trail type settings. | Confirmed in the public guide. | Unsupported | AFS has no visual trail contract. |
| Random | Controls projectile visibility, knockback, damage holograms, firework spawning, block transformation, and region restrictions. | Confirmed in the public guide. | Unsupported | Effects and region integration require separate AFS designs. |
| breakAnimation | Adds block crack animation settings and bounds. | Confirmed in the public guide. | Unsupported | Paper visual behavior is outside the current core model. |
| dynamicSpread | Adjusts spread based on movement, stance, zoom, elapsed ticks, and a maximum. | Confirmed in the public guide. | Transformed candidate | AFS spread and timing abstractions are not implemented; exact semantics need a fixture. |
| itemHoldEffects | Configures durability lock, hidden attributes, gun weight, and held particles. | Confirmed in the public guide. | Unsupported | Item representation and player-facing effects are not part of the current scope. |
| CustomBreakBlocks | Controls block breaking, blacklist behavior, and regeneration timing. | Confirmed in the public guide. | Unsupported | World modification requires explicit safety and permission design. |
| homingProjectiles | Configures lock radius, crosshair lock, obstruction checks, and messages. | Confirmed in the public guide. | Unsupported | AFS hit detection, homing, and localization are not implemented. |
| ActionBarReload | Module area documented in the guide. | Confirmed module name; field-level coverage incomplete. | Unknown | Accepted fields and timing semantics need separate inventory work. |
| Attachments | Adds configurable attachments, limits, crafting commands, and attachment-specific effects. | Confirmed in the public guide. | Requires user input | AFS attachment schema and item state model do not exist. |
| Skins | Adds skin names, crafting actions, item identifiers, and durability values. | Confirmed in the public guide. | Unsupported | Resource-pack and item-appearance behavior are not an AFS contract. |
| Visual reload | Listed in the CrackShotPlus documentation and permissions. | Confirmed module/feature area. | Unknown | Exact file schema and runtime timing need versioned fixtures. |
| Shoot | Includes custom shooting sounds, disabled regions, required hands, commands, spread and fire-rate effects, trails, and projectile control in public wiki material. | Confirmed in public wiki extracts. | Transformed or unsupported | Each field requires independent source/version evidence; no blanket mapping is claimed. |
| Hit, Kill, Damage, Explode, Scope, Reload | Listed as independent guide areas or module categories. | Confirmed module areas; full field inventory incomplete. | Unknown | No AFS target schema exists for most fields. |
| Permissions | Includes use, attachment, ammo, visual reload, trail, skin, held-particle, and killfeed permissions. | Confirmed in the public wiki guide. | Unsupported | AFS permission design is not defined by this issue. |

This is an initial inventory, not complete field coverage. Confirmed means the source documents the area, not that every accepted value, default, or runtime interaction is known.

## Version and source status

The SpigotMC guide reports a last-modified date of 2024-11-23. The reviewed pages do not establish a single CrackShotPlus version range that AFS can declare compatible.

Until a versioned release and representative fixture are selected:

- CrackShotPlus version support is Unknown.
- CrackShot and CrackShotPlus pairing requirements are Confirmed.
- Module field defaults and cross-module precedence are Unknown.
- AFS compatibility and conversion coverage are Unsupported.

## Candidate mapping rules

No converter is implemented. These are design candidates only:

1. Load CrackShot and CrackShotPlus sources as separate inputs.
2. Resolve CrackShotPlus entries by the exact referenced CrackShot weapon title before any explicit normalization.
3. Report missing base CrackShot weapons as diagnostics rather than silently creating a firearm.
4. Convert only fields with a documented source version, key path, accepted values, and defined AFS target.
5. Report direct, transformed, approximate, unsupported, and unknown fields separately.
6. Never copy resource-pack files, sounds, models, or plugin code into AFS without a separate permission and licensing review.
7. Preserve unknown source keys in a future migration report.

## Missing evidence and fixture request

No user-provided or synthetic CrackShotPlus fixture is committed by this issue.

A future converter test plan needs authorized, sanitized paired fixtures containing:

- The matching CrackShot weapon configuration.
- The CrackShotPlus entry for the same weapon title.
- One trail or projectile-effect configuration.
- One dynamic-spread configuration with movement and tick values.
- One attachment or skin configuration with its item/lore assumptions.
- One reload or ammo-related configuration.
- One configuration containing an unsupported world-modification or command field.
- Exact CrackShot and CrackShotPlus versions.

Before any fixture is committed, its owner must remove server names, addresses, usernames, tokens, and unrelated private configuration, confirm sharing permission, and identify whether it is synthetic, public, or user-provided.

## Open questions

- Which CrackShotPlus release and CrackShot release should AFS inventory first?
- Which module defaults and precedence rules are stable across releases?
- Which fields alter CrackShot runtime behavior versus only item presentation?
- How should resource-pack identifiers be represented without copying third-party assets?
- Which permissions and commands have safe AFS equivalents?
- What paired fixture demonstrates attachments, skins, ammo, reload, and dynamic spread together?

Until these questions are answered, CrackShotPlus conversion remains unimplemented and unsupported.
