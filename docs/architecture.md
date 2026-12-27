# AFS Architecture Foundation

This document describes the initial multi-module boundary. It is an architecture foundation, not a claim that gameplay or migration support is implemented.

## Initial modules

| Module | Responsibility | Paper dependency | Current contents |
|---|---|---|---|
| afs-api | Stable public API-facing types | No | Public API marker |
| afs-core | Paper-independent domain and validation types | No | FirearmId value type |
| afs-platform-paper | Paper events, item integration, and platform adapters | Yes, compile-only | PaperPlatformAdapter boundary |
| afs-plugin | Plugin entry point, lifecycle wiring, descriptor, and distribution JAR | Yes, compile-only | JavaPlugin entry point and plugin.yml |

The final server installation remains one distribution JAR produced by afs-plugin.

## Dependency direction

The intended dependency direction is:

    afs-api
       ^
       |
    afs-core
       ^
       |
    afs-platform-paper
       ^
       |
    afs-plugin

In Gradle terms:

- afs-core depends on afs-api.
- afs-platform-paper depends on afs-api and afs-core.
- afs-plugin depends on afs-api, afs-core, and afs-platform-paper.
- afs-core must not import Paper or Bukkit classes.
- afs-platform-paper directly depends on the Paper API for platform adapters.
- afs-plugin also directly depends on the Paper API with compileOnly for its JavaPlugin entry point and distribution assembly. The Paper API is not packaged into the final JAR.

The root project is an aggregator. It owns shared version and Java toolchain properties, while afs-plugin owns the final plugin artifact and its version consistency check.

## Deferred modules

The following planned modules are intentionally not created by this issue:

- afs-storage: configuration loading, locale preferences, and persistent state.
- afs-migration-api: shared converter types and diagnostic reports.
- afs-migration-crackshot: CrackShot converter.
- afs-migration-crackshotplus: CrackShotPlus converter.
- afs-migration-weaponmechanics: WeaponMechanics converter.
- afs-migration-weaponmechanicsplus: WeaponMechanicsPlus converter.
- afs-testkit: reusable test fixtures and helpers.

They will be introduced only when their dependency and acceptance criteria are defined.

## Current limitations

- No firearm firing, ammunition, reload, damage, or player-state behavior is implemented.
- No converter or migration report implementation is included.
- No storage or localization implementation is included.
- No Paper server runtime test is included.
- The Java/Paper combination remains the build candidate documented by the build foundation; it is not a Supported compatibility declaration.
