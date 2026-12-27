# CrackShot Source-Document Inspection Boundary

The `afs-migration-crackshot` module provides a safe, Paper-independent parser for a CrackShot-style YAML document. It is an inspection boundary for future reporting and conversion; it does not convert a weapon into AFS gameplay behavior.

## Accepted inspection shape

The parser expects a YAML mapping whose keys are source weapon IDs and whose values are nested mappings:

```yaml
Carbine:
  Item_Information:
    Item_Type: 258
  Shooting:
    Projectile_Damage: 5
```

The parser preserves weapon order, source key names, nested mappings, lists, scalar values, and fields that are not yet understood. It rejects duplicate YAML mapping keys and does not silently discard data.

## Evidence classification

- Source plugin: `CrackShot`.
- Source version scope: `Unknown`.
- Fixture status in the parser tests: `Synthetic`.
- Evidence status: the parser accepts a documented shape; it does not establish that a particular CrackShot release accepts every value or layout.
- Conversion status: no conversion is performed.

Malformed YAML and invalid document structure have separate failure categories. The parser does not download, inspect, or decompile a CrackShot JAR, and it does not claim Java, Minecraft, Paper, or runtime compatibility.

## Deferred work

Future converter work must define version-specific field evidence, source fixtures, AFS mappings, validation, unsupported behavior, and behavioral gaps before producing conversion output. Unknown source fields must remain available to migration reporting rather than being silently dropped.

## Inventory report

`CrackShotInventoryReportGenerator` implements the generic `MigrationConverter<CrackShotDocument>` boundary so callers can invoke the inventory through the common migration API. It emits one `MigrationReportEntry` for each scalar field, list item, and empty container path. The report records the observed value type, but keeps evidence and conversion status as `Unknown`, leaves `afsPath` empty, marks the fixture as `Missing`, and adds a manual action requesting an exact source version and an authorized or public fixture.

This SPI connection is an inventory adapter only. The resulting report is a structured record of what was observed in an input document; it is not a compatibility result, a complete field inventory for a release, or converted AFS configuration.
