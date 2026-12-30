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

## YAML serialization boundary

The `afs-storage` module implements a Paper-independent YAML codec for this model. See [the YAML configuration format](configuration-yaml.md) for the document shape and read-failure categories.

The codec currently:

- Parses the documented YAML shape into `AfsConfiguration`.
- Serializes `AfsConfiguration` with stable field ordering.
- Preserves schemaVersion, firearm order, and firearm values.
- Rejects duplicate firearm IDs, invalid numeric values, malformed YAML, unknown fields, and unsupported schema versions with distinct diagnostics.

The schema and storage modules remain Paper-independent. The plugin command boundary can reload the existing file through the configuration coordinator and hand the validated snapshot to the Paper adapter, but the current project still does not:

- Provide a Paper server runtime compatibility test or gameplay-state reload.
- Migrate between AFS schema versions.
- Define ammunition, reload, player-state, localization, storage, or command configuration.
- Validate a complete gameplay or server configuration beyond the current domain model and YAML shape.

Future serialization and migration work must preserve schemaVersion, firearm order, duplicate-ID rejection, and the distinction between malformed input, unsupported schema versions, and invalid fields. `UNSUPPORTED_SCHEMA` means that an explicit migration path is required; it does not add support for that version. The YAML codec does not silently convert schema versions or claim runtime Paper compatibility.

The storage boundary now provides `AfsConfigurationSchemaMigrator` and `AfsSchemaMigration` for explicitly registered transformations. It validates a current-version document unchanged, follows only a deterministic exact-version chain, rejects missing or ambiguous paths and cycles, and validates the final output through the current YAML codec. No historical migration is registered by AFS yet, so this infrastructure does not add support for any older or newer schema version and is not wired into plugin startup or reload.
