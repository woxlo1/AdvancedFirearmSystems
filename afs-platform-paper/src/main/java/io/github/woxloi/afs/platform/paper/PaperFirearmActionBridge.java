package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import io.github.woxloi.afs.core.PlayerFirearmActionResult;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

/**
 * Resolves tagged Paper items and delegates actions to the core state service.
 *
 * <p>This bridge does not register events or decide interaction policy. A
 * future listener may choose when to call it and how to present the result.</p>
 */
public final class PaperFirearmActionBridge {
    private final PerPlayerFirearmStateService stateService;
    private final PaperFirearmItemIdentity itemIdentity;

    public PaperFirearmActionBridge(
            PerPlayerFirearmStateService stateService,
            PaperFirearmItemIdentity itemIdentity
    ) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
        this.itemIdentity = Objects.requireNonNull(itemIdentity, "itemIdentity");
    }

    /**
     * Delegates firing only when the item has a valid firearm identity.
     *
     * @param playerId player UUID
     * @param item item being used
     * @param nowNanos caller-provided non-negative timestamp
     * @return core result for a tagged item, or empty for an untagged/invalid item
     */
    public Optional<PlayerFirearmActionResult> fire(
            UUID playerId,
            ItemStack item,
            long nowNanos
    ) {
        Objects.requireNonNull(playerId, "playerId");
        return itemIdentity.read(item)
                .map(firearmId -> stateService.fire(playerId, firearmId, nowNanos));
    }

    /**
     * Delegates reload only when the item has a valid firearm identity.
     *
     * @param playerId player UUID
     * @param item item being reloaded
     * @return core result for a tagged item, or empty for an untagged/invalid item
     */
    public Optional<PlayerFirearmActionResult> reload(UUID playerId, ItemStack item) {
        Objects.requireNonNull(playerId, "playerId");
        return itemIdentity.read(item)
                .map(firearmId -> stateService.reload(playerId, firearmId));
    }
}
