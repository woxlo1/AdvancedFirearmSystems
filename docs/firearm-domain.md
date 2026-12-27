# Firearm Domain Model

The initial firearm domain model is Paper-independent and lives in afs-core.

## Implemented fields

FirearmDefinition currently contains:

- FirearmId: a lowercase identifier using letters, digits, and underscores.
- fireRatePerSecond: a finite value greater than zero.
- magazineCapacity: a positive integer.

The definition is immutable. Construction rejects missing identifiers, non-finite or non-positive firing rates, and non-positive magazine capacities.

## Deferred behavior

This model does not yet implement:

- Paper event handling or firing.
- Ammunition consumption.
- Reload state or cancellation.
- Cooldowns or scheduler integration.
- Damage, hit detection, range, spread, or recoil.
- Player-specific state.
- Configuration loading or serialization.
- Migration from source plugins.

Those concepts require separate design and acceptance criteria before implementation.

## Configuration validation and diagnostics

`FirearmDefinitionValidator` validates raw definition input before a
`FirearmDefinition` is constructed. It returns an immutable
`ConfigurationValidationResult` containing ordered
`ConfigurationDiagnostic` values.

Each diagnostic has:

- `severity`: `ERROR` or `WARNING`.
- `path`: a stable field path such as `id`.
- `message`: an English, non-localized explanation.

The current validator reports required and range/format errors for
`id`, `fireRatePerSecond`, and `magazineCapacity`. Diagnostics are emitted
in the stable field order `id`, `fireRatePerSecond`,
`magazineCapacity`. A result is valid when it contains no `ERROR`
diagnostics.

This contract intentionally does not parse files, load or persist configuration,
localize player-facing messages, migrate source-plugin settings, or integrate
with Paper. Those concerns require separate designs and acceptance criteria.
