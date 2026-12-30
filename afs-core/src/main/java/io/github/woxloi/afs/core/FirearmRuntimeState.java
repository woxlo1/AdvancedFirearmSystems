package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Immutable runtime state for one configured firearm.
 *
 * @param firearmId firearm identifier
 * @param ammunition remaining rounds in the magazine
 * @param nextAllowedShotNanos earliest timestamp at which another shot is allowed
 */
public record FirearmRuntimeState(
        FirearmId firearmId,
        int ammunition,
        long nextAllowedShotNanos
) {
    public FirearmRuntimeState {
        Objects.requireNonNull(firearmId, "firearmId");
        if (ammunition < 0) {
            throw new IllegalArgumentException("ammunition must not be negative");
        }
        if (nextAllowedShotNanos < 0) {
            throw new IllegalArgumentException("nextAllowedShotNanos must not be negative");
        }
    }
}
