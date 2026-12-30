package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Result of one firearm state transition.
 *
 * @param outcome transition outcome
 * @param state resulting state, or null for UNKNOWN_FIREARM
 */
public record FirearmActionResult(
        FirearmActionOutcome outcome,
        FirearmRuntimeState state
) {
    public FirearmActionResult {
        Objects.requireNonNull(outcome, "outcome");
        if (outcome == FirearmActionOutcome.UNKNOWN_FIREARM) {
            if (state != null) {
                throw new IllegalArgumentException(
                        "UNKNOWN_FIREARM results must not contain a runtime state"
                );
            }
        } else if (state == null) {
            throw new IllegalArgumentException(
                    outcome + " results must contain a runtime state"
            );
        }
    }
}
