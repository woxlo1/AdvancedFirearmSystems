package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.PlayerFirearmActionResult;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * Paper event boundary for tagged AFS firearm actions.
 *
 * <p>The listener classifies the interaction, delegates through the existing
 * action bridge, and cancels only a recognized interaction carrying a valid
 * firearm identity. It does not present results or create gameplay effects.</p>
 */
public final class PaperFirearmInteractionListener implements Listener {
    private final PaperFirearmActionBridge actionBridge;
    private final LongSupplier clockNanos;

    public PaperFirearmInteractionListener(
            PaperFirearmActionBridge actionBridge,
            LongSupplier clockNanos
    ) {
        this.actionBridge = Objects.requireNonNull(actionBridge, "actionBridge");
        this.clockNanos = Objects.requireNonNull(clockNanos, "clockNanos");
    }

    /**
     * Handles the narrow AFS interaction policy.
     *
     * @param event Paper player interaction event
     */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        PaperFirearmInteraction interaction = PaperFirearmInteraction.from(
                event.getAction(),
                event.getPlayer().isSneaking()
        );
        if (interaction == PaperFirearmInteraction.NONE) {
            return;
        }

        Optional<PlayerFirearmActionResult> result = switch (interaction) {
            case FIRE -> actionBridge.fire(
                    event.getPlayer().getUniqueId(),
                    event.getItem(),
                    nextTimestamp()
            );
            case RELOAD -> actionBridge.reload(
                    event.getPlayer().getUniqueId(),
                    event.getItem()
            );
            case NONE -> Optional.empty();
        };
        if (result.isPresent()) {
            event.setCancelled(true);
        }
    }

    private long nextTimestamp() {
        long timestamp = clockNanos.getAsLong();
        if (timestamp < 0) {
            throw new IllegalStateException("clockNanos must return a non-negative value");
        }
        return timestamp;
    }
}
