# Platform Support Matrix

This matrix records only evidence available for the AFS repository. It does not convert source-plugin documentation into AFS platform support.

## AFS platform status

| AFS release line | Required Java | Minecraft | Paper | Status | Evidence | CI build | Server test |
|---|---|---|---|---|---|---|---|
| Initial documentation baseline | Not determined | Not determined | Not determined | Untested | No AFS build or platform target has been committed | Not run | Not run |

### Status definitions

- **Supported**: included in CI and maintained as an explicit project target.
- **Compatible**: build or API compatibility has been checked, but it is not part of the maintained CI target set.
- **Untested**: theoretically possible or under consideration, but not verified.
- **Unsupported**: explicitly outside the maintained compatibility scope.

### Current decision

No Java, Minecraft, or Paper version is selected as an AFS target yet. The project must first establish its build foundation and verify the Paper API requirements. Until then, all platform fields remain "Not determined" and the overall status remains "Untested".

The following have not been performed:

- Java toolchain verification.
- Paper API compilation.
- Minecraft/Paper version matrix testing.
- Runtime testing on a Paper server.
- Folia compatibility testing.
- API compatibility testing across multiple Paper versions.

## Evidence requirements for future updates

A row may be changed from "Untested" only when the corresponding evidence is recorded:

1. The exact Java, Minecraft, and Paper versions are named.
2. The source of the version requirement is linked.
3. The build or API verification command is recorded.
4. CI coverage is stated separately from local verification.
5. Server testing is stated separately from compilation.
6. Known API limitations are documented.

A successful compile must not be described as a successful server test. A source plugin's published support range must not be described as an AFS support range.
