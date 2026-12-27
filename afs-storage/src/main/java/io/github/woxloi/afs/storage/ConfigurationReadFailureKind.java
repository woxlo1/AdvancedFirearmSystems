package io.github.woxloi.afs.storage;

/**
 * Categories of failure while reading an AFS YAML configuration document.
 */
public enum ConfigurationReadFailureKind {
    MALFORMED_YAML,
    UNKNOWN_FIELD,
    INVALID_SCHEMA
}
