package io.github.woxloi.afs.core;

import java.util.Objects;

/**
 * Immutable domain definition for a firearm's basic firing configuration.
 */
public record FirearmDefinition(
        FirearmId id,
        double fireRatePerSecond,
        int magazineCapacity
) {

    public FirearmDefinition {
        Objects.requireNonNull(id, "id");
        if (!Double.isFinite(fireRatePerSecond) || fireRatePerSecond <= 0.0) {
            throw new IllegalArgumentException("fireRatePerSecond must be a finite value greater than zero");
        }
        if (magazineCapacity <= 0) {
            throw new IllegalArgumentException("magazineCapacity must be greater than zero");
        }
    }
}
