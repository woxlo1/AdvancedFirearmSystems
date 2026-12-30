package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import io.github.woxloi.afs.core.PlayerFirearmActionOutcome;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Test;

public final class PaperFirearmInteractionListenerTest {
    private static final UUID PLAYER_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000201");

    @Test
    void taggedPrimaryLeftClickDelegatesFireAndCancelsEvent() {
        PerPlayerFirearmStateService stateService = stateService();
        stateService.stateForPlayer(PLAYER_ID);
        PaperFirearmInteractionListener listener = listener(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine")),
                () -> 10L
        );
        PlayerInteractEvent event = event(Action.LEFT_CLICK_AIR, false);

        listener.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertEquals(
                PlayerFirearmActionOutcome.FIRED,
                stateService.snapshotForPlayer(PLAYER_ID)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void taggedSneakingRightClickDelegatesReloadAndCancelsEvent() {
        PerPlayerFirearmStateService stateService = stateService();
        stateService.stateForPlayer(PLAYER_ID);
        stateService.fire(PLAYER_ID, new FirearmId("carbine"), 0L);
        PaperFirearmInteractionListener listener = listener(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine")),
                () -> 10L
        );
        PlayerInteractEvent event = event(Action.RIGHT_CLICK_BLOCK, true);

        listener.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertEquals(
                2,
                stateService.snapshotForPlayer(PLAYER_ID)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void untaggedOrMalformedItemDoesNotCancelOrCreateState() {
        PerPlayerFirearmStateService stateService = stateService();
        PaperFirearmInteractionListener listener = listener(
                stateService,
                ignored -> PaperFirearmItemIdentity.parseFirearmId("bad-id"),
                () -> 10L
        );
        PlayerInteractEvent event = event(Action.LEFT_CLICK_BLOCK, false);

        listener.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertTrue(stateService.existingStateForPlayer(PLAYER_ID).isEmpty());
    }

    @Test
    void nonAfsInteractionIsNotCancelledOrResolved() {
        PerPlayerFirearmStateService stateService = stateService();
        stateService.stateForPlayer(PLAYER_ID);
        boolean[] resolved = {false};
        PaperFirearmInteractionListener listener = listener(
                stateService,
                ignored -> {
                    resolved[0] = true;
                    return Optional.of(new FirearmId("carbine"));
                },
                () -> -1L
        );
        PlayerInteractEvent event = event(Action.RIGHT_CLICK_AIR, false);

        listener.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertFalse(resolved[0]);
    }

    @Test
    void recognizedFireRequiresANonNegativeClockValue() {
        PerPlayerFirearmStateService stateService = stateService();
        stateService.stateForPlayer(PLAYER_ID);
        PaperFirearmInteractionListener listener = listener(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine")),
                () -> -1L
        );

        assertThrows(
                IllegalStateException.class,
                () -> listener.onPlayerInteract(event(Action.LEFT_CLICK_AIR, false))
        );
    }

    private static PaperFirearmInteractionListener listener(
            PerPlayerFirearmStateService stateService,
            PaperFirearmItemResolver resolver,
            java.util.function.LongSupplier clock
    ) {
        return new PaperFirearmInteractionListener(
                new PaperFirearmActionBridge(stateService, resolver),
                clock
        );
    }

    private static PerPlayerFirearmStateService stateService() {
        return new PerPlayerFirearmStateService(
                new AfsConfiguration(
                        new AfsSchemaVersion("0.1"),
                        List.of(new FirearmDefinition(new FirearmId("carbine"), 10.0, 2))
                )
        );
    }

    private static PlayerInteractEvent event(Action action, boolean sneaking) {
        return new PlayerInteractEvent(
                player(sneaking),
                action,
                null,
                null,
                BlockFace.SELF
        );
    }

    private static Player player(boolean sneaking) {
        return (Player) Proxy.newProxyInstance(
                Player.class.getClassLoader(),
                new Class<?>[] {Player.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "getUniqueId" -> PLAYER_ID;
                    case "isSneaking" -> sneaking;
                    default -> defaultValue(method.getReturnType());
                }
        );
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0F;
        }
        if (type == double.class) {
            return 0D;
        }
        return null;
    }
}
