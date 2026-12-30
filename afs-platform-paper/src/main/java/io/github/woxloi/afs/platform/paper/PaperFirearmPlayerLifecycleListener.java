package io.github.woxloi.afs.platform.paper;

import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import java.util.Objects;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Owns the in-memory AFS state boundary for Paper player lifecycle events.
 *
 * <p>This listener initializes one state owner on join and removes only that
 * owner on quit. It does not handle firearm interactions, presentation,
 * persistence, or gameplay effects.</p>
 */
public final class PaperFirearmPlayerLifecycleListener implements Listener {
    private final PerPlayerFirearmStateService stateService;

    public PaperFirearmPlayerLifecycleListener(PerPlayerFirearmStateService stateService) {
        this.stateService = Objects.requireNonNull(stateService, "stateService");
    }

    /**
     * Initializes the joining player's in-memory state owner.
     *
     * @param event player join event
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        stateService.stateForPlayer(event.getPlayer().getUniqueId());
    }

    /**
     * Removes the quitting player's in-memory state owner.
     *
     * @param event player quit event
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        stateService.removePlayer(event.getPlayer().getUniqueId());
    }
}
