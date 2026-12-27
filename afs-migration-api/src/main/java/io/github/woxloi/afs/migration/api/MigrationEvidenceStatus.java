package io.github.woxloi.afs.migration.api;

/**
 * Evidence confidence for a source configuration record.
 */
public enum MigrationEvidenceStatus {
    CONFIRMED,
    INFERRED,
    USER_PROVIDED,
    UNKNOWN,
    UNSUPPORTED
}
