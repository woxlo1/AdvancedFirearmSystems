package io.github.woxloi.afs.platform.paper;

import java.util.Objects;
import org.bukkit.event.block.Action;

/**
 * Deterministic action policy for tagged AFS firearm items.
 *
 * <p>This policy only classifies an interaction. It does not resolve item
 * identity, mutate player state, cancel events, or create gameplay effects.</p>
 */
public enum PaperFirearmInteraction {
    FIRE,
    RELOAD,
    NONE;

    /**
     * Maps a Paper interaction and sneaking state to an AFS action.
     *
     * @param action Paper interaction action
     * @param sneaking whether the player is sneaking
     * @return the classified AFS action
     */
    public static PaperFirearmInteraction from(Action action, boolean sneaking) {
        Objects.requireNonNull(action, "action");

        if (!sneaking && (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK)) {
            return FIRE;
        }
        if (sneaking && (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK)) {
            return RELOAD;
        }
        return NONE;
    }
}
