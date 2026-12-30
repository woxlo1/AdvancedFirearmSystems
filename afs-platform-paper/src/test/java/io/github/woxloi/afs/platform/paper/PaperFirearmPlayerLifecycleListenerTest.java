package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import io.github.woxloi.afs.core.FirearmStateService;
import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;

public final class PaperFirearmPlayerLifecycleListenerTest {
    private static final UUID PLAYER_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000301");
    private static final UUID OTHER_PLAYER_ID =
            UUID.fromString("00000000-0000-0000-0000-000000000302");

    @Test
    void joinCreatesOnePlayerStateOwner() {
        PerPlayerFirearmStateService stateService = stateService();
        PaperFirearmPlayerLifecycleListener listener =
                new PaperFirearmPlayerLifecycleListener(stateService);

        listener.onPlayerJoin(new PlayerJoinEvent(player(PLAYER_ID), (String) null));

        assertTrue(stateService.existingStateForPlayer(PLAYER_ID).isPresent());
    }

    @Test
    void duplicateJoinPreservesTheExistingStateOwner() {
        PerPlayerFirearmStateService stateService = stateService();
        PaperFirearmPlayerLifecycleListener listener =
                new PaperFirearmPlayerLifecycleListener(stateService);
        listener.onPlayerJoin(new PlayerJoinEvent(player(PLAYER_ID), (String) null));
        FirearmStateService firstOwner =
                stateService.existingStateForPlayer(PLAYER_ID).orElseThrow();

        listener.onPlayerJoin(new PlayerJoinEvent(player(PLAYER_ID), (String) null));

        assertSame(
                firstOwner,
                stateService.existingStateForPlayer(PLAYER_ID).orElseThrow()
        );
    }

    @Test
    void quitRemovesOnlyTheQuittingPlayer() {
        PerPlayerFirearmStateService stateService = stateService();
        stateService.stateForPlayer(PLAYER_ID);
        stateService.stateForPlayer(OTHER_PLAYER_ID);
        PaperFirearmPlayerLifecycleListener listener =
                new PaperFirearmPlayerLifecycleListener(stateService);

        listener.onPlayerQuit(new PlayerQuitEvent(player(PLAYER_ID), (String) null));

        assertTrue(stateService.existingStateForPlayer(PLAYER_ID).isEmpty());
        assertTrue(stateService.existingStateForPlayer(OTHER_PLAYER_ID).isPresent());
    }

    @Test
    void quittingUnknownPlayerIsANoop() {
        PerPlayerFirearmStateService stateService = stateService();
        PaperFirearmPlayerLifecycleListener listener =
                new PaperFirearmPlayerLifecycleListener(stateService);

        listener.onPlayerQuit(new PlayerQuitEvent(player(PLAYER_ID), (String) null));

        assertTrue(stateService.existingStateForPlayer(PLAYER_ID).isEmpty());
    }

    private static PerPlayerFirearmStateService stateService() {
        return new PerPlayerFirearmStateService(
                new AfsConfiguration(
                        new AfsSchemaVersion("0.1"),
                        List.of(new FirearmDefinition(new FirearmId("carbine"), 10.0, 2))
                )
        );
    }

    private static Player player(UUID playerId) {
        return (Player) Proxy.newProxyInstance(
                Player.class.getClassLoader(),
                new Class<?>[] {Player.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("getUniqueId")) {
                        return playerId;
                    }
                    return defaultValue(method.getReturnType());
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
