# AFS Configuration Schema Contract

The initial AFS configuration model is Paper-independent and currently lives in afs-core.

## Implemented model

AfsConfiguration contains:

- AfsSchemaVersion: a nonblank schema version value.
- firearms: an ordered immutable list of FirearmDefinition values.

Construction rejects null entries and duplicate FirearmId values. The original insertion order is preserved, and callers cannot mutate the stored list.

The current firearm definition contains:

- FirearmId.
- fireRatePerSecond.
- magazineCapacity.

This is an in-memory model contract. It is not a complete gameplay or server configuration schema.

## Deferred serialization

The current project does not yet:

- Parse YAML or another configuration format.
- Serialize AfsConfiguration to a file.
- Load or reload configuration from a Paper server.
- Migrate between AFS schema versions.
- Define ammunition, reload, player-state, localization, storage, or command configuration.
- Validate a complete configuration document beyond the current domain model.

Future serialization and migration work must preserve schemaVersion, firearm order, duplicate-ID rejection, and the distinction between invalid input and unknown fields.
