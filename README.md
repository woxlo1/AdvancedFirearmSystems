# AdvancedFirearmSystems

AdvancedFirearmSystems (AFS) is planned as a MIT-licensed Minecraft Paper firearm plugin with migration support for CrackShot, CrackShotPlus, WeaponMechanics, and WeaponMechanicsPlus.

This repository is currently at the documentation foundation stage. No runtime implementation, build system, converter, CI workflow, or Paper server verification has been committed.

## Project status

### Implemented

- Initial project scope documentation.
- Evidence categories for migration research.
- An explicit platform support matrix.
- Initial public-source research status for the four target plugins.

### Planned

- Build and version-management foundation.
- Core firearm and configuration models.
- Migration API and diagnostic reports.
- Independent converters for each source plugin.
- Localized player-facing messages.
- Automated tests and CI.

### Experimental

- None.

### Unsupported

- Complete or lossless conversion from any source plugin.
- Automatic compatibility claims for unverified Java, Minecraft, or Paper versions.
- Runtime support for source-plugin internals or JAR decompilation.

### Untested

- All AFS runtime behavior.
- All Paper server behavior.
- All converter behavior.
- All declared platform combinations.

See [the platform support matrix](docs/platform-support.md) for the current evidence-backed status.

## Migration research

The migration work is documentation-first. Each source plugin is tracked independently:

- [Source research status](docs/migration/sources.md)
- [Migration compatibility matrix](docs/migration/compatibility-matrix.md)

A configuration field will not be treated as directly convertible merely because its name appears similar to an AFS concept. Each mapping must record its source, confidence, conversion type, validation needs, fixture reference, and limitations.

## Evidence policy

Research uses these categories:

- **Confirmed**: directly supported by an accessible authoritative source or executed verification.
- **Inferred**: reasoned from multiple sources but not directly verified.
- **User-provided**: supplied by a user with permission to share it.
- **Unknown**: not sufficiently verified.
- **Unsupported**: intentionally outside the current implementation scope.

Unverified platform versions, source-plugin behaviors, and server results remain explicitly marked as Unknown or Untested.

## Verification status

- Build: not available; no build system has been committed.
- Unit tests: not run; no test suite exists yet.
- GitHub Actions: not configured.
- Paper server test: not run.
- Release artifact: not available.
- Complete migration coverage: not implemented.

CI setup is intentionally tracked as a separate future issue.

## Contributions

Development instructions and contribution policy will be added as the project foundation evolves. All developer-facing documentation, issue text, branch names, commit messages, and pull request text are written in English.
