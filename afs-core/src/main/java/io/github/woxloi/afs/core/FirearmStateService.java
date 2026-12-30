package io.github.woxloi.afs.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Deterministic, Paper-independent firearm ammunition and cooldown state service.
 *
 * <p>Callers provide a non-negative nanosecond timestamp. This class never
 * reads a system clock, schedules work, or handles player state.</p>
 */
public final class FirearmStateService {
    private final Map<FirearmId, FirearmDefinition> definitions;
    private final Map<FirearmId, Long> cooldownsNanos;
    private final Map<FirearmId, FirearmRuntimeState> states;

    public FirearmStateService(AfsConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration");

        Map<FirearmId, FirearmDefinition> configuredDefinitions = new LinkedHashMap<>();
        Map<FirearmId, Long> configuredCooldowns = new LinkedHashMap<>();
        Map<FirearmId, FirearmRuntimeState> initialStates = new LinkedHashMap<>();
        for (FirearmDefinition definition : configuration.firearms()) {
            FirearmId firearmId = definition.id();
            configuredDefinitions.put(firearmId, definition);
            configuredCooldowns.put(firearmId, cooldownNanos(definition));
            initialStates.put(
                    firearmId,
                    new FirearmRuntimeState(firearmId, definition.magazineCapacity(), 0)
            );
        }
        definitions = Map.copyOf(configuredDefinitions);
        cooldownsNanos = Map.copyOf(configuredCooldowns);
        states = new LinkedHashMap<>(initialStates);
    }

    /**
     * Attempts one shot using the supplied monotonic timestamp.
     *
     * @param firearmId firearm to fire
     * @param nowNanos caller-provided non-negative timestamp
     * @return explicit transition outcome and resulting state
     */
    public FirearmActionResult fire(FirearmId firearmId, long nowNanos) {
        Objects.requireNonNull(firearmId, "firearmId");
        requireTimestamp(nowNanos);

        FirearmRuntimeState current = states.get(firearmId);
        if (current == null) {
            return new FirearmActionResult(FirearmActionOutcome.UNKNOWN_FIREARM, null);
        }
        if (nowNanos < current.nextAllowedShotNanos()) {
            return new FirearmActionResult(FirearmActionOutcome.COOLDOWN, current);
        }
        if (current.ammunition() == 0) {
            return new FirearmActionResult(FirearmActionOutcome.EMPTY_MAGAZINE, current);
        }

        FirearmRuntimeState next = new FirearmRuntimeState(
                firearmId,
                current.ammunition() - 1,
                safeAdd(nowNanos, cooldownsNanos.get(firearmId))
        );
        states.put(firearmId, next);
        return new FirearmActionResult(FirearmActionOutcome.FIRED, next);
    }

    /**
     * Restores one firearm to its configured magazine capacity.
     *
     * @param firearmId firearm to reload
     * @return explicit transition outcome and resulting state
     */
    public FirearmActionResult reload(FirearmId firearmId) {
        Objects.requireNonNull(firearmId, "firearmId");

        FirearmDefinition definition = definitions.get(firearmId);
        if (definition == null) {
            return new FirearmActionResult(FirearmActionOutcome.UNKNOWN_FIREARM, null);
        }

        FirearmRuntimeState reloaded = new FirearmRuntimeState(
                firearmId,
                definition.magazineCapacity(),
                0
        );
        states.put(firearmId, reloaded);
        return new FirearmActionResult(FirearmActionOutcome.RELOADED, reloaded);
    }

    /**
     * Returns the current state for one configured firearm.
     *
     * @param firearmId firearm identifier
     * @return current state, or empty for an unknown identifier
     */
    public Optional<FirearmRuntimeState> state(FirearmId firearmId) {
        Objects.requireNonNull(firearmId, "firearmId");
        return Optional.ofNullable(states.get(firearmId));
    }

    /**
     * Returns a defensive snapshot of all firearm states.
     *
     * @return immutable state snapshot
     */
    public Map<FirearmId, FirearmRuntimeState> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(states));
    }

    private static long cooldownNanos(FirearmDefinition definition) {
        double interval = 1_000_000_000d / definition.fireRatePerSecond();
        if (!Double.isFinite(interval) || interval > Long.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "fireRatePerSecond produces an unrepresentable nanosecond interval: "
                            + definition.fireRatePerSecond()
            );
        }
        return Math.max(1L, (long) Math.ceil(interval));
    }

    private static long safeAdd(long timestamp, long interval) {
        if (timestamp > Long.MAX_VALUE - interval) {
            return Long.MAX_VALUE;
        }
        return timestamp + interval;
    }

    private static void requireTimestamp(long timestamp) {
        if (timestamp < 0) {
            throw new IllegalArgumentException("nowNanos must not be negative");
        }
    }
}
