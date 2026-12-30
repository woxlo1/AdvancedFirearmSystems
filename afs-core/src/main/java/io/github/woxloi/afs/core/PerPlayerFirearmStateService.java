package io.github.woxloi.afs.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Owns independent in-memory firearm state for each player UUID.
 *
 * <p>This class accepts UUID values rather than Paper Player objects. It does
 * not persist state, read a clock, schedule work, or handle server events.</p>
 */
public final class PerPlayerFirearmStateService {
    private AfsConfiguration configuration;
    private final Map<UUID, FirearmStateService> playerStates = new LinkedHashMap<>();

    public PerPlayerFirearmStateService(AfsConfiguration configuration) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
    }

    /**
     * Replaces the configuration and discards all player-owned runtime state.
     *
     * <p>Existing ammunition and cooldown state is intentionally not migrated.
     * The next lookup initializes from the replacement configuration.</p>
     *
     * @param replacement validated replacement configuration
     * @return number of player state owners discarded
     */
    public int replaceConfiguration(AfsConfiguration replacement) {
        Objects.requireNonNull(replacement, "replacement");
        configuration = replacement;
        int discarded = playerStates.size();
        playerStates.clear();
        return discarded;
    }

    /**
     * Returns the existing state owner or initializes a full-magazine owner.
     *
     * @param playerId player UUID
     * @return stable in-memory state owner until removed
     */
    public FirearmStateService stateForPlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return playerStates.computeIfAbsent(
                playerId,
                ignored -> new FirearmStateService(configuration)
        );
    }

    /**
     * Returns a state owner only when the player is already tracked.
     *
     * @param playerId player UUID
     * @return existing owner, or empty when the player is unknown
     */
    public Optional<FirearmStateService> existingStateForPlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return Optional.ofNullable(playerStates.get(playerId));
    }

    /**
     * Fires one firearm for a tracked player.
     *
     * @param playerId player UUID
     * @param firearmId firearm identifier
     * @param nowNanos caller-provided non-negative timestamp
     * @return explicit player and firearm transition outcome
     */
    public PlayerFirearmActionResult fire(
            UUID playerId,
            FirearmId firearmId,
            long nowNanos
    ) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(firearmId, "firearmId");

        FirearmStateService state = playerStates.get(playerId);
        if (state == null) {
            return new PlayerFirearmActionResult(
                    PlayerFirearmActionOutcome.UNKNOWN_PLAYER,
                    null
            );
        }
        return map(state.fire(firearmId, nowNanos));
    }

    /**
     * Reloads one firearm for a tracked player.
     *
     * @param playerId player UUID
     * @param firearmId firearm identifier
     * @return explicit player and firearm transition outcome
     */
    public PlayerFirearmActionResult reload(UUID playerId, FirearmId firearmId) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(firearmId, "firearmId");

        FirearmStateService state = playerStates.get(playerId);
        if (state == null) {
            return new PlayerFirearmActionResult(
                    PlayerFirearmActionOutcome.UNKNOWN_PLAYER,
                    null
            );
        }
        return map(state.reload(firearmId));
    }

    /**
     * Removes one player's in-memory state.
     *
     * @param playerId player UUID
     * @return true when a state owner was removed
     */
    public boolean removePlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return playerStates.remove(playerId) != null;
    }

    /**
     * Returns a defensive snapshot for one tracked player.
     *
     * @param playerId player UUID
     * @return immutable firearm snapshot, or empty for an unknown player
     */
    public Optional<Map<FirearmId, FirearmRuntimeState>> snapshotForPlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        FirearmStateService state = playerStates.get(playerId);
        return state == null
                ? Optional.empty()
                : Optional.of(state.snapshot());
    }

    /**
     * Returns defensive snapshots for every tracked player.
     *
     * @return immutable nested snapshot
     */
    public Map<UUID, Map<FirearmId, FirearmRuntimeState>> snapshot() {
        Map<UUID, Map<FirearmId, FirearmRuntimeState>> snapshot = new LinkedHashMap<>();
        playerStates.forEach((playerId, state) -> snapshot.put(playerId, state.snapshot()));
        return Collections.unmodifiableMap(snapshot);
    }

    private static PlayerFirearmActionResult map(FirearmActionResult result) {
        PlayerFirearmActionOutcome outcome = switch (result.outcome()) {
            case FIRED -> PlayerFirearmActionOutcome.FIRED;
            case COOLDOWN -> PlayerFirearmActionOutcome.COOLDOWN;
            case EMPTY_MAGAZINE -> PlayerFirearmActionOutcome.EMPTY_MAGAZINE;
            case RELOADED -> PlayerFirearmActionOutcome.RELOADED;
            case UNKNOWN_FIREARM -> PlayerFirearmActionOutcome.UNKNOWN_FIREARM;
        };
        return new PlayerFirearmActionResult(outcome, result.state());
    }
}
