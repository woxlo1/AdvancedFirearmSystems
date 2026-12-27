# Migration Fixture Intake Template

Copy this template into an external intake record before requesting or reviewing a migration fixture. Do not put secrets, private server identifiers, credentials, JARs, resource packs, or unlicensed third-party assets in the repository.

## Fixture identity

- Fixture identifier:
- Source plugin:
- Source addon(s), if any:
- Source version:
- Companion plugin versions:
- Java version:
- Minecraft version:
- Paper/Spigot version:
- Scenario:
- Requested test coverage:

## Origin and permission

- Origin category: `Synthetic` / `Public` / `Authorized user-provided`
- Origin URL or private intake reference:
- Owner or permission contact:
- Permission statement for repository storage:
- License and use notes:
- Expiration or revocation conditions:

## Included material

- Included configuration paths:
- Included companion metadata:
- Omitted paths and reason:
- Expected source keys or behaviors:
- Expected unknown/unsupported behavior:

## Sanitization checklist

- [ ] Server IPs, hostnames, ports, domains, and private URLs removed.
- [ ] Usernames, UUIDs, player names, emails, and staff names removed.
- [ ] Passwords, tokens, API keys, webhooks, private keys, and credentials removed.
- [ ] Absolute paths, cloud links, and private repository links removed.
- [ ] Unrelated permissions, economy, world, and plugin configuration removed.
- [ ] JARs, source code, resource packs, models, sounds, and images excluded or separately licensed.
- [ ] Reviewer and review date recorded.
- [ ] Redaction did not change the declared scenario, or the change is documented.

## Review decision

- Sanitization reviewer:
- Review date:
- Decision: `Accepted` / `Needs redaction` / `Rejected`
- Fixture status: `missing` / `synthetic` / `public` / `authorized-user-provided` / `rejected`
- Known limitations:
- Follow-up required:

An accepted fixture is still not compatibility proof by itself. Link it to field evidence and tests only after the source version, validation result, expected behavior, and gaps are recorded.
