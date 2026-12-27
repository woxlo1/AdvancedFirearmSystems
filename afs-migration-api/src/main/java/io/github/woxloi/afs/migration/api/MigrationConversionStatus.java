package io.github.woxloi.afs.migration.api;

/**
 * Conversion outcome for a source configuration record.
 */
public enum MigrationConversionStatus {
    DIRECT,
    TRANSFORMED,
    APPROXIMATE,
    REQUIRES_USER_INPUT,
    UNSUPPORTED,
    UNKNOWN
}
