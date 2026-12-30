# Platform Support Matrix

This matrix records only evidence available for the AFS repository. It does not convert source-plugin documentation into AFS platform support.

## AFS platform status

| AFS release line | Required Java | Minecraft | Paper | Status | Evidence | CI build | Server test |
|---|---|---|---|---|---|---|---|
| 0.1.0-alpha.1 build candidate | 21 | 1.21.10 and 1.21.11 | Paper API 1.21.11-R0.1-SNAPSHOT; stable runtime builds resolved per smoke run | Startup-smoke evidence only; not Supported or Compatible | Gradle build candidate plus dedicated Paper startup smoke matrix; see [build and CI foundation](build-and-ci.md) | Build workflow verifies the Java 21 candidate and runs tests; Paper runtime workflow covers both versions | Paper starts AFS, verifies enablement and adapter initialization, then stops the temporary server |

The runtime smoke evidence is limited to startup, plugin enablement, and platform-adapter initialization. It does not verify gameplay, connected-player behavior, persistence, command interaction through a client, or complete API compatibility.

## Recorded verification evidence

The main-branch merge commit was verified by the [Build workflow run](https://github.com/woxlo1/AdvancedFirearmSystems/actions/runs/52710949983) and the [Paper runtime smoke workflow run](https://github.com/woxlo1/AdvancedFirearmSystems/actions/runs/52710950016). The build job passed on Java 21 with Paper API 1.21.11-R0.1-SNAPSHOT. The runtime matrix passed with stable Paper build 130 for Minecraft 1.21.10 and build 133 for Minecraft 1.21.11; both runs recorded AFS enablement and Paper platform-adapter initialization.

### Status definitions

- **Supported**: included in CI and maintained as an explicit project target.
- **Compatible**: build or API compatibility has been checked, but it is not part of the maintained CI target set.
- **Startup-smoke evidence**: a temporary Paper server started and initialized AFS, but the result is not a complete compatibility or gameplay test.
- **Untested**: theoretically possible or under consideration, but not verified.
- **Unsupported**: explicitly outside the maintained compatibility scope.

### Current decision

The current build candidate is Java 21 with Paper API 1.21.11-R0.1-SNAPSHOT. The dedicated runtime smoke matrix verifies Java 21 startup on Paper 1.21.10 and 1.21.11. These values are evidence-backed candidates only; no Java, Minecraft, or Paper combination is marked Supported or Compatible by AFS.

The following have been performed:

- Java 21 toolchain provisioning in CI.
- Paper API compilation and distribution build for 1.21.11-R0.1-SNAPSHOT.
- Unit-test execution in the build workflow.
- Temporary Paper server startup smoke tests for 1.21.10 and 1.21.11.
- AFS enablement and Paper platform-adapter initialization checks.

The following have not been performed:

- A complete Paper API compatibility review across versions.
- Gameplay testing for firing, ammunition, reload, damage, or player state.
- Connected-player command or interaction testing.
- Persistence, migration, or upgrade testing on a running server.
- Folia compatibility testing.

## Evidence requirements for future updates

A row may be changed from "Untested" only when the corresponding evidence is recorded:

1. The exact Java, Minecraft, and Paper versions are named.
2. The source of the version requirement is linked.
3. The build or API verification command is recorded.
4. CI coverage is stated separately from local verification.
5. Server testing is stated separately from compilation.
6. Known API limitations are documented.

A successful compile must not be described as a successful server test. A source plugin's published support range must not be described as an AFS support range.
