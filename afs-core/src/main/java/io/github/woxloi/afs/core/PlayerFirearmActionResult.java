package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Result of one per-player firearm state transition.
 *
 * @param outcome explicit player and firearm transition outcome
 * @param state resulting firearm state, or null for an unknown player/firearm
 */
public record PlayerFirearmActionResult(
        PlayerFirearmActionOutcome outcome,
        FirearmRuntimeState state
) {
    public PlayerFirearmActionResult {
        Objects.requireNonNull(outcome, "outcome");
        boolean noState = outcome == PlayerFirearmActionOutcome.UNKNOWN_PLAYER
                || outcome == PlayerFirearmActionOutcome.UNKNOWN_FIREARM;
        if (noState && state != null) {
            throw new IllegalArgumentException(outcome + " results must not contain a runtime state");
        }
        if (!noState && state == null) {
            throw new IllegalArgumentException(outcome + " results must contain a runtime state");
        }
    }
}
