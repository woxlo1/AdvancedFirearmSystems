package io.github.woxloi.afs.migration.api;

/**
 * Fixture evidence state for a migration record.
 */
public enum MigrationFixtureStatus {
    MISSING,
    SYNTHETIC,
    PUBLIC,
    AUTHORIZED_USER_PROVIDED,
    REJECTED
}
