package io.github.woxloi.afs.core;

/**
 * Outcome of a Paper-independent firearm state transition.
 */
public enum FirearmActionOutcome {
    FIRED,
    COOLDOWN,
    EMPTY_MAGAZINE,
    RELOADED,
    UNKNOWN_FIREARM
}
