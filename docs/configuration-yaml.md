# AFS YAML Configuration

The `afs-storage` module provides a Paper-independent YAML boundary for the in-memory model defined by `afs-core`.

## Document shape

The first document shape is:

```yaml
schemaVersion: '0.1'
firearms:
  - id: carbine
    fireRatePerSecond: 10.0
    magazineCapacity: 30
```

The root document contains exactly these fields:

- `schemaVersion`: exactly `'0.1'`, the only schema version currently handled by this codec.

The current codec accepts only schema version `0.1`. Future or unknown schema versions are rejected with `UNSUPPORTED_SCHEMA` until an explicit migration path is implemented; they are never interpreted using the current document rules. This diagnostic does not make any newer version Supported.
- `firearms`: an ordered list of firearm definitions.

Each firearm contains exactly these fields:

- `id`: lowercase letters, digits, and underscores, as required by `FirearmId`.
- `fireRatePerSecond`: a finite number greater than zero.
- `magazineCapacity`: an integer greater than zero.

Field order in the input is not significant. Firearm list order is preserved. The writer emits fields in the documented order so generated files remain stable for review and tests.

## Read failures

The codec distinguishes four failure categories:

- `MALFORMED_YAML`: the text cannot be parsed as YAML.
- `UNSUPPORTED_SCHEMA`: `schemaVersion` is well-formed but is not handled by the current codec and requires an explicit migration path.
- `UNKNOWN_FIELD`: a top-level or firearm field is not part of this schema.
- `INVALID_SCHEMA`: a required field is absent, a value has the wrong type, or a domain validation rule fails.

Duplicate YAML mapping keys are rejected by the parser. Duplicate firearm IDs are rejected by `AfsConfiguration` and reported as `INVALID_SCHEMA`.

## File store

`AfsConfigurationFileStore` provides single-file UTF-8 I/O above the codec. It replaces an existing target file, does not create parent directories, and validates the serialized configuration before opening the target for writing. Filesystem failures are reported as `IOException`; YAML, unsupported-schema, and handled-schema failures retain their typed `ConfigurationReadException` or validation behavior.

This is configuration file I/O only. It does not implement Paper reload, runtime persistence, schema migration, or source-plugin compatibility.

## Limitations

This boundary does not load or reload a Paper server, execute a historical schema migration, preserve comments, or define gameplay, ammunition, localization, command, or runtime persistence settings. `UNSUPPORTED_SCHEMA` is a migration-required diagnostic only; a future migration must explicitly handle the `schemaVersion` value. The storage module provides an explicit migration registry, but no historical transformation is registered and this codec does not silently convert versions.
