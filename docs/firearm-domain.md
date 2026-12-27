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
