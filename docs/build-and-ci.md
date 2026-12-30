# Build and CI Foundation

Research snapshot: 2026-12-27.

## Build method

AFS uses Gradle with the Kotlin DSL.

This choice follows the Paper project setup documentation, which describes Gradle Kotlin DSL as the primary project setup: https://docs.papermc.io/paper/dev/project-setup/

The build uses the Paper Maven repository and a compile-only Paper API dependency. Production modules keep Paper API out of the distribution artifact. The plugin command tests add the same API as a test-only dependency so command-boundary tests can compile and run; this test dependency is not packaged.

The Gradle version is pinned in gradle.properties and in both GitHub Actions workflows. The current value is 8.14.3.

## Central version source

The authoritative project version is projectVersion in gradle.properties.

The build derives all of the following from that value:

- Gradle project version.
- Distribution JAR version and filename.
- Implementation-Version manifest entry.
- plugin.yml version.
- Release tag validation.

The verifyVersionConsistency task fails if the archive name or embedded plugin descriptor does not match the authoritative version.

## Platform candidates

The current build candidate is intentionally not a support declaration:

| Candidate | Java | Minecraft/Paper | Status | Evidence |
|---|---:|---|---|---|
| Build candidate | 21 | Paper API 1.21.11-R0.1-SNAPSHOT | Build candidate; not Supported | Paper documentation lists Java 21 for Paper 1.20 through 1.21.11 and documents the pre-26.1 API version format |
| Runtime smoke matrix | 21 | Paper 1.21.10 and 1.21.11 | Startup smoke matrix; not Supported | Each version resolves its own stable server build and records the result in CI logs |

Paper's server requirements page states that Paper 1.20 through 1.21.11 use Java 21, while Paper 26.1 and newer use Java 25: https://docs.papermc.io/paper/getting-started/

The project setup guide documents 1.21.11-R0.1-SNAPSHOT as the pre-26.1 API version format and shows newer 26.3.build.* coordinates: https://docs.papermc.io/paper/dev/project-setup/

AFS has a Paper startup smoke matrix for 1.21.10 and 1.21.11, but has not completed a compatibility review or gameplay test across those API versions. No candidate in this document is labeled Supported or Compatible.

Future platform decisions must record:

- Exact Java, Minecraft, and Paper versions.
- The source of the requirement.
- Build verification result.
- CI matrix coverage.
- Paper server test result.
- Known API limitations.

## Pull request CI

.github/workflows/build.yml runs on pull requests and selected pushes. It:

1. Checks out the repository.
2. Provisions Temurin Java 21.
3. Provisions Gradle 8.14.3.
4. Verifies version consistency.
5. Builds the distribution.
6. Runs the test task.
7. Reports whether test source files are present.

The matrix currently contains one build candidate only. This is a build validation matrix, not a Supported compatibility matrix.

## Paper runtime smoke test

.github/workflows/paper-runtime-smoke.yml runs the Java 21 matrix on pull requests, main pushes, and manual dispatch. Each entry covers Paper 1.21.10 or 1.21.11, resolves its latest stable Paper server build from the official Downloads Service, logs the resolved build identifier and URL, verifies its published SHA-256, builds the AFS distribution, starts a temporary headless server, and checks that AFS enables and initializes the Paper platform adapter.

A successful run verifies plugin startup and adapter initialization for the exact Paper build resolved by that run. It does not establish a Supported compatibility status, test gameplay, or cover another Java/Minecraft/Paper combination.

## Release build workflow

.github/workflows/release-build.yml runs for tags matching v*. It:

1. Reads the project version from Gradle.
2. Verifies that the tag equals v<projectVersion>.
3. Builds the distribution and runs the version-consistency check.
4. Validates the single expected artifact at `afs-plugin/build/libs/advanced-firearm-systems-<projectVersion>.jar`.
5. Uploads that validated JAR as a workflow artifact.
6. Creates a GitHub Release with the validated tag and attaches the same JAR.

The final distribution artifact is owned by `afs-plugin`; the repository-root `build/libs` path is not used. Pull-request CI does not execute the publishing steps because this workflow is triggered only by version tags. The workflow refuses to replace an existing release for the same tag. This Issue prepares the workflow; no release tag or GitHub Release is created by the change.

## Current verification limits

- The Paper runtime smoke workflow verifies startup and adapter initialization for Java 21 on Paper 1.21.10 and 1.21.11; it is not a full compatibility or gameplay test.
- The two-version matrix is runtime smoke evidence only and does not establish a Supported API matrix.
- No release tag or GitHub Release has been created.
- Unit tests are implemented for the Paper-independent domain, migration API and inventories, configuration model and YAML codec, startup loading, reload coordination/application, command permissions/outcomes, and localized messages.
- The CI workflow executes the Gradle test task and reports the test-source state; it does not replace or disable test execution.
