# AdvancedFirearmSystems

AdvancedFirearmSystems (AFS) is a planned MIT-licensed Minecraft Paper firearm plugin with migration research for CrackShot, CrackShotPlus, WeaponMechanics, and WeaponMechanicsPlus.

The repository now contains the project foundation and Paper-independent contracts. Paper plugin startup configuration loading, narrow tagged-item interaction and player-lifecycle boundaries, and a two-version Paper runtime smoke matrix are implemented, but gameplay effects, persistence, full Paper compatibility verification, and source-plugin converters are not.

## Project status

### Implemented

- Gradle Kotlin DSL build with centralized project version, Java toolchain, and plugin artifact consistency checks.
- Pull-request CI and a tag-triggered release workflow; validated tags build, upload, and publish the distribution JAR as a GitHub Release.
- Initial multi-module architecture and Paper dependency boundary.
- Paper-independent firearm domain and immutable configuration model.
- Paper-independent firearm firing, ammunition, cooldown, and reload state transitions driven by caller-provided timestamps; Paper integration stays outside this module.
- Paper-independent per-player UUID state ownership with explicit lifecycle removal, configuration-replacement reset, and defensive snapshots; it is in-memory only and does not use Paper Player objects or persistence.
- Paper-side item identity uses the plugin-owned PersistentDataContainer firearm_id key, a narrow PlayerInteractEvent boundary maps primary left-click to fire and sneaking right-click to reload through the core bridge, and join/quit events own in-memory player state; no projectile, damage, message, persistence, or visible gameplay effect is attached.
- Paper-independent migration evidence and report contracts.
- Paper-independent YAML configuration serialization with explicit malformed-input, unknown-field, and invalid-schema diagnostics.
- An explicit Paper-independent schema migration registry that executes only registered exact-version transformations; no historical migration is registered yet.
- Paper plugin startup loading of one validated UTF-8 configuration file with a packaged default.
- Paper-independent configuration coordination that replaces the accepted snapshot only after a successful existing-file reload; it does not reload Paper or gameplay state.
- Startup wiring passes the validated immutable configuration into the Paper platform adapter, resets in-memory player state on accepted configuration replacement, and registers the narrow tagged-item interaction and player-lifecycle boundaries.
- A Paper runtime smoke-test workflow starts official Paper 1.21.10 and 1.21.11 build candidates and verifies AFS enablement plus adapter initialization; it is not a Supported compatibility declaration.
- Permission-protected `/afs status` and `/afs reload` commands reporting or replacing the accepted configuration snapshot with English and Japanese baseline messages.
- Evidence-based platform and source-plugin research documents.

### Current modules

- `afs-api`: public API-facing marker types.
- `afs-core`: Paper-independent firearm domain, validation, schema version, and configuration model.
- `afs-migration-api`: Paper-independent migration source, status, and report contracts.
- `afs-migration-crackshot`: Paper-independent CrackShot-style document inspection and research inventory; it does not implement conversion or compatibility support.
- `afs-storage`: Paper-independent YAML configuration codec and UTF-8 single-file store.
- `afs-platform-paper`: compile-only Paper platform boundary, tagged-item identity, core action bridge, narrow interaction listener, and in-memory player lifecycle listener.
- `afs-plugin`: Paper plugin entry point, Paper-independent startup configuration loading, localized permission-protected status/reload commands, interaction/lifecycle-listener registration, and distribution JAR assembly.

See [the architecture foundation](docs/architecture.md) for dependency direction and module boundaries.

### Planned or deferred

- Paper compatibility verification beyond the two-version startup smoke matrix, player-facing message handling, projectiles, damage, hit detection, persistence, and gameplay player state.
- Historical schema migrations and persistent server state beyond the current single-file YAML boundary.
- Broader localized player-facing messages beyond the status-command English/Japanese baseline.
- Broader authorization policy beyond the status-command permission node.
- Independent converters for the four source plugins.
- Authorized source-plugin fixtures and converter-backed tests.
- Paper gameplay/runtime compatibility testing beyond startup smoke coverage.

## Compatibility and evidence status

No Java, Minecraft, or Paper combination is declared Supported by AFS. The current Java 21 and Paper API 1.21.11-R0.1-SNAPSHOT values are build candidates documented with their evidence; they are not runtime compatibility claims.

See [the platform support matrix](docs/platform-support.md) and [the build and CI foundation](docs/build-and-ci.md) for the exact status, CI coverage, and verification limits.

Source-plugin documentation is research evidence only. It does not establish AFS compatibility or lossless conversion. The project does not download or decompile source-plugin JARs.

## Configuration

- [AFS configuration schema contract](docs/configuration-schema.md)
- [AFS YAML configuration format](docs/configuration-yaml.md)

The current YAML boundary and single-file store preserve schema version, firearm order, and firearm values. The Paper-independent configuration coordinator can load an initial snapshot and replace it only after a successful read and validation of the existing file. Paper plugin startup loading, configuration handoff, the permission-protected localized status/reload commands, the narrow tagged-item action boundary, and the join/quit lifecycle boundary are implemented; the action boundary does not spawn projectiles, apply damage, detect hits, send player-facing action messages, persist runtime state, or claim Paper server runtime compatibility. The lifecycle boundary is in-memory only. The core firearm and per-player state services remain deterministic domain foundations. Configuration replacement explicitly discards per-player state rather than migrating or persisting it.

## Migration research

The migration work is documentation-first and tracks each source plugin independently:

- [Source research status](docs/migration/sources.md)
- [Migration compatibility matrix](docs/migration/compatibility-matrix.md)
- [Migration evidence record format](docs/migration/evidence-format.md)
- [Migration fixture request](docs/migration/fixture-request.md)

A field is not treated as directly convertible merely because its name resembles an AFS concept. Each mapping must record its source, version scope, evidence status, conversion type, validation needs, fixture reference, and limitations.

## Verification limits

- CI currently validates the build candidate on Java 21 with the documented Paper API coordinate.
- Unit tests exist for the Paper-independent domain, migration API, configuration model, YAML codec, startup configuration loader, reload-coordinator snapshot replacement/failure retention, reload-command permissions/outcomes, localized status/reload-message formatting including permission denial, the Paper interaction policy/listener boundary, and the Paper player lifecycle boundary.
- Startup-loader, command, message-formatting, and interaction-boundary tests do not establish gameplay or Paper compatibility.
- The Paper runtime smoke matrix verifies startup and adapter initialization for resolved Paper 1.21.10 and 1.21.11 builds; no Supported or gameplay compatibility claim is made.
- No Supported multi-version Paper matrix or source-plugin converter test is claimed; the current matrix is startup smoke evidence only.
- No GitHub Release has been created by this project yet.

Unverified platform versions, source-plugin behavior, and server results remain explicitly marked Unknown or Untested.

## Contributions

Development instructions and contribution policy will be added as the project foundation evolves. Developer-facing documentation, issue text, branch names, commit messages, and pull request text are written in English.
