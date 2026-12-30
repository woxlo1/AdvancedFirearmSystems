package io.github.woxloi.afs.storage;

/**
 * Categories of failure while reading an AFS YAML configuration document.
 */
public enum ConfigurationReadFailureKind {
    MALFORMED_YAML,
    UNSUPPORTED_SCHEMA,
    UNKNOWN_FIELD,
    INVALID_SCHEMA
}
