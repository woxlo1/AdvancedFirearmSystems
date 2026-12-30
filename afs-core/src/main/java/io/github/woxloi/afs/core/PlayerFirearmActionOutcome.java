package io.github.woxloi.afs.core;

/**
 * Outcome of a per-player firearm state transition.
 */
public enum PlayerFirearmActionOutcome {
    FIRED,
    COOLDOWN,
    EMPTY_MAGAZINE,
    RELOADED,
    UNKNOWN_PLAYER,
    UNKNOWN_FIREARM
}
