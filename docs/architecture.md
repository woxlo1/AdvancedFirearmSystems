# AFS Architecture Foundation

This document describes the current multi-module boundaries. It is an architecture description, not a claim that gameplay, source-plugin compatibility, or Paper runtime support is implemented.

## Modules

| Module | Responsibility | Project dependencies | Platform dependency | Current contents |
|---|---|---|---|---|
| afs-api | Stable public API-facing types | None | None | Public API marker |
| afs-core | Paper-independent firearm domain and validation types | `api(afs-api)` | None | Firearm domain, identifiers, schema, and validation |
| afs-platform-paper | Paper item identity, core action bridge, interaction and player lifecycle boundaries, events, and platform adapters | `api(afs-api)`, `implementation(afs-core)` | Paper API `compileOnly` | PaperPlatformAdapter boundary, validated configuration handoff, plugin-owned firearm_id item tag, tagged-item delegation, narrow PlayerInteractEvent listener, and in-memory PlayerJoinEvent/PlayerQuitEvent state ownership; no projectile or damage behavior |
| afs-plugin | Plugin entry point, lifecycle wiring, descriptor, and final distribution artifact | `implementation(afs-api)`, `implementation(afs-core)`, `implementation(afs-platform-paper)`, `implementation(afs-storage)` | Paper API `compileOnly` for the `JavaPlugin` entry point | JavaPlugin entry point, Paper-independent startup loader and configuration coordinator, adapter wiring, permission-protected localized status/reload commands, and plugin.yml |
| afs-storage | Paper-independent AFS configuration YAML serialization and single-file I/O | `api(afs-core)` | None | YAML codec, UTF-8 file store, and explicit read failures/diagnostics |
| afs-migration-api | Paper-independent migration evidence, report, status, and converter contracts | None | None | MigrationReport, MigrationConverter, status counts, and invariants |
| afs-migration-crackshot | Paper-independent CrackShot-style document inspection and research inventory | `api(afs-migration-api)` | None | Safe YAML parser and Unknown/Missing evidence inventory |

The final server installation remains one distribution artifact owned by `afs-plugin`. Paper API is compile-only for both Paper-facing modules and is not packaged as a server dependency by this project boundary.

## Dependency direction

The current dependency graph below uses arrows from a module to a project dependency:

    afs-plugin
    |-- afs-api
    |-- afs-core --> afs-api
    |-- afs-platform-paper --> afs-core --> afs-api
    `-- afs-storage --> afs-core --> afs-api

    afs-migration-crackshot --> afs-migration-api

In Gradle terms:

- `afs-core` exposes `afs-api` and must not import Paper or Bukkit classes.
- `afs-storage` exposes `afs-core`, keeps SnakeYAML as an implementation dependency, and provides UTF-8 single-file I/O without creating parent directories or adding Paper runtime behavior.
- `afs-platform-paper` exposes `afs-api`, uses `afs-core`, and directly depends on the Paper API with `compileOnly`. Its adapter retains the validated immutable configuration, owns the in-memory per-player state service, resets that state on accepted configuration replacement, and exposes the tagged-item action bridge to the narrow interaction listener. The listener only classifies primary left-click as fire and sneaking right-click as reload, cancels recognized tagged actions, and does not implement projectiles, damage, hit detection, messages, or persistence. The lifecycle listener creates one state owner on join and removes it on quit.
- `afs-plugin` uses `afs-api`, `afs-core`, `afs-platform-paper`, and `afs-storage`. It directly depends on the Paper API with `compileOnly` because its `JavaPlugin` entry point and command boundary are compiled in this module. During startup it delegates one validated configuration file to a Paper-independent configuration coordinator, selects localized messages at the Paper command boundary, enforces distinct status and reload permissions, registers the status/reload command entry point, constructs the platform adapter and registers its interaction and player lifecycle listeners, passes the coordinator's accepted snapshot into the platform adapter, and then enables the adapter. The reload path validates the existing file without creating a default, replaces the adapter snapshot and resets in-memory player state only after success, and reports a fixed failure message while retaining the previous snapshot on failure. This is a command and narrow action-boundary implementation with a two-version Paper runtime smoke workflow that verifies plugin startup and adapter initialization for Paper 1.21.10 and 1.21.11; it does not reload gameplay state or establish a compatibility suite. The Paper API is not packaged into the final artifact.
- `afs-migration-api` has no runtime platform dependency.
- `afs-migration-crackshot` exposes `afs-migration-api` and uses SnakeYAML only for its Paper-independent document parser.
- The migration modules do not depend on Paper, Bukkit, source-plugin JARs, source-plugin runtime objects, or private fixtures.

The root project is an aggregator. It owns shared version and Java toolchain properties, while `afs-plugin` owns the final plugin artifact and its version consistency check.

## Migration boundary

`afs-migration-api` defines an evidence-preserving report and converter SPI. `afs-migration-crackshot` currently parses a CrackShot-style document and emits a research inventory through that SPI. Its entries remain Unknown with Missing fixtures and no AFS target mappings when exact version evidence is unavailable.

This is document inspection and migration research, not a CrackShot compatibility converter. The migration reports do not establish lossless conversion, source-plugin support, or Java/Minecraft/Paper compatibility.

## Deferred modules

The following planned modules are not currently created:

- `afs-migration-crackshotplus`: CrackShotPlus-specific inspection and conversion work.
- `afs-migration-weaponmechanics`: WeaponMechanics-specific inspection and conversion work.
- `afs-migration-weaponmechanicsplus`: WeaponMechanicsPlus-specific inspection and conversion work.
- `afs-testkit`: reusable migration fixtures and test helpers.

They will be introduced only when their dependency and acceptance criteria are defined. No source-plugin JARs, private fixtures, or third-party assets are part of these deferred boundaries.

## Current limitations

- The Paper-independent core now implements deterministic firearm firing, ammunition, cooldown, and reload state transitions from caller-provided timestamps, plus in-memory per-player UUID ownership with explicit removal, configuration-replacement reset, and defensive snapshots. The Paper platform module now carries a plugin-owned firearm_id item tag, an optional core action bridge, a narrow PlayerInteractEvent boundary for tagged fire/reload actions, and an in-memory PlayerJoinEvent/PlayerQuitEvent lifecycle boundary, but no projectile, damage, hit detection, player-facing messages, persistence, or player-state gameplay behavior is implemented.
- No source-plugin compatibility converter is implemented.
- `afs-plugin` startup loading, configuration handoff, the Paper-independent configuration coordinator, and the localized permission-protected English/Japanese status/reload commands are implemented; no Paper server gameplay runtime test, gameplay-state reload beyond in-memory reset, runtime persistence, historical schema migration, broader localization, or broader permission policy is included; the lifecycle boundary is in-memory only. The storage module has an explicit schema migration registry, but no historical migration is registered or wired into plugin startup/reload.
- Paper-independent startup-loader, reload, localized command, interaction policy, interaction listener, and player lifecycle listener tests exist. A dedicated Paper runtime smoke workflow verifies startup and adapter initialization for Java 21 on Paper 1.21.10 and 1.21.11; no gameplay runtime test or Supported compatibility matrix is included.
- The Java/Paper combination remains a build candidate documented by the build foundation; it is not a Supported compatibility declaration.
