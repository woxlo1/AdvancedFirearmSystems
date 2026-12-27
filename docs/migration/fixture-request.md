# Migration Fixture Request and Review Checklist

This document defines how AFS requests, reviews, and stores migration fixtures. It does not request plugin JARs and does not authorize copying third-party code or assets.

Use the [fixture intake template](fixture-intake-template.md) for every proposed fixture. The template is an intake aid; it is not permission to submit private material.

## Current status

No authorized user-provided migration fixture is currently available or committed.

A fixture is not compatibility proof by itself. A fixture becomes test evidence only when its source version, scenario, validation result, and limitations are recorded.

## Fixture categories

Every fixture must have exactly one origin category:

| Category | Requirements |
| --- | --- |
| Synthetic | Created by AFS from confirmed public documentation. Label as synthetic and never present it as a real server configuration. |
| Public | Retrieved from a public source with a stable URL and documented license or use terms. |
| Authorized user-provided | Supplied by a person who confirms they own or may share the content and approves repository storage after sanitization. |

If origin or sharing permission is unclear, the fixture must not be committed.

## Minimum metadata

Every proposed fixture must include a metadata record before review:

| Field | Required content |
| --- | --- |
| Fixture identifier | Stable name that does not contain a server name or private path. |
| Source plugin | CrackShot, CrackShotPlus, WeaponMechanics, or WeaponMechanicsPlus. |
| Source version | Exact version or explicit Unknown value. |
| Dependency versions | Required companion plugins and versions, where applicable. |
| Origin category | Synthetic, Public, or Authorized user-provided. |
| Origin reference | Public URL or private intake reference; never include credentials. |
| Permission statement | Who authorized sharing and what repository use is allowed. |
| Sanitization status | Reviewer and date confirming redaction. |
| License/use notes | Applicable license or explicit permission limits. |
| Scenario | Minimal, advanced, reload, ammunition, projectile, effect, attachment, or other scenario. |
| Expected coverage | Inventory paths and behavior the fixture is intended to test. |
| Known limitations | Missing modules, version uncertainty, or synthetic assumptions. |

## Required sanitization

Before a fixture is stored, remove:

- Server IP addresses, hostnames, ports, domains, and private URLs.
- Usernames, UUIDs, player names, emails, and staff names.
- Passwords, API keys, tokens, webhook URLs, private keys, and credentials.
- Absolute filesystem paths, cloud-storage links, and private repository links.
- Unrelated server configuration, permissions, economy data, world data, and plugin settings.
- Private comments or metadata that identify the server or its owner.
- Resource-pack archives, models, sounds, images, JARs, and copied plugin source unless a separate license review explicitly permits them.

Preserve only the minimum configuration paths needed for the declared scenario. Redaction must not change the behavior being tested without documenting the change.

## Minimum scenario matrix

| Source plugin | Minimum useful scenarios |
| --- | --- |
| CrackShot | One simple weapon; one automatic or burst weapon; ammunition and reload; projectile or hit behavior; effects or sounds; one advanced module. |
| CrackShotPlus | Paired CrackShot weapon and CrackShotPlus entry; one trail or effect; dynamic spread; attachment or skin; reload or ammo feature; one unsupported command or region feature. |
| WeaponMechanics | Info and Shoot baseline; Spread/Recoil/Scope; Reload and Ammo; Projectile/Damage/Explosion; Firearm_Action or Melee; one unknown key. |
| WeaponMechanicsPlus | Base WeaponMechanics weapon; attachment and placeholder folders; numeric attachment modifier; Fire_Mode order with ammo identifier and attachment requirement; one reload/scope/projectile modifier. |

A paired fixture must include all referenced base configurations and companion-plugin metadata. A plugin-specific file without its required base configuration is incomplete.

## Intake and review process

1. Receive only the minimum requested configuration paths.
2. Record the origin category, source version, permission statement, and intended scenario.
3. Scan the proposed files for secrets, private identifiers, unrelated data, JARs, archives, and copied assets.
4. Ask for redaction or reject the submission when any unsafe content remains.
5. Confirm that the redacted fixture still represents the declared scenario.
6. Record reviewer, review date, sanitization status, and license/use notes.
7. Store the fixture only after the review record is complete.
8. Link the fixture to field-level evidence records and converter tests only after validation.

## Rejection and quarantine rules

Do not commit a fixture when:

- The owner cannot confirm authorization to share it.
- It contains secrets or private server identifiers.
- It is a full server export rather than a minimal scenario.
- It includes a JAR, resource pack, source code, or third-party asset without explicit permission.
- Its source plugin or version cannot be identified and the uncertainty is material.
- Redaction would make the scenario impossible to interpret.
- The license or use restrictions prohibit repository storage.
- The submitter asks AFS to infer permission from public availability alone.

Unsafe or unclear submissions must remain outside the repository and be deleted or returned according to the intake channel's retention policy. Do not copy them into temporary repository paths.

## Fixture status vocabulary

Use one status in evidence records:

- missing: no fixture is available.
- synthetic: created from confirmed public documentation.
- public: source and license/use terms are recorded.
- authorized-user-provided: permission, origin, and sanitization are recorded.
- rejected: unsafe, unauthorized, or insufficient; do not link it as test evidence.

Fixture status does not determine conversion status. A public or authorized fixture can still expose Unknown or Unsupported behavior.

## Test evidence requirements

A fixture-backed test record must state:

- Exact source plugin and version scope.
- Input file paths and output destination, if conversion exists.
- Expected recognized, transformed, approximate, unsupported, and unknown fields.
- Source preservation expectation.
- AFS validation result.
- Repeat-run or idempotency result, when applicable.
- Known behavior not covered by the fixture.

Synthetic fixtures must remain labeled synthetic in test names, documentation, and reports.

## Conversion admission checklist

Before a source field is used in a converter mapping, the reviewer must confirm all of the following:

1. The source plugin and exact version scope are recorded, or the unresolved version is explicitly marked Unknown.
2. The full source path, type, accepted values, and documented meaning are recorded.
3. The intended AFS target semantics are defined independently of the source field name.
4. The conversion status is selected from the evidence vocabulary and is supported by a stated rule.
5. Input and output validation rules are testable and have a failure result.
6. Unknown fields, unsupported behavior, approximations, required user decisions, and behavioral gaps have separate report paths.
7. Fixture origin, permission, sanitization, license/use notes, and limitations are complete when fixture evidence is claimed.
8. No Java, Minecraft, Paper, or source-plugin compatibility claim is inferred from documentation or a compile-only result.

If any check is incomplete, the field remains research-only with `Unknown`, `Requires user input`, or `Unsupported` conversion status. A field-name match is never sufficient for `Direct`, `Transformed`, or `Approximate` conversion.
