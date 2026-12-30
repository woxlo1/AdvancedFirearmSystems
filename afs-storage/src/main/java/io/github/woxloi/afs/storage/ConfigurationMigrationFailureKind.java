package io.github.woxloi.afs.storage;

/**
 * Typed failure categories for explicit AFS schema migration selection and execution.
 */
public enum ConfigurationMigrationFailureKind {
    MISSING_PATH,
    AMBIGUOUS_PATH,
    CYCLE,
    INVALID_OUTPUT
}
