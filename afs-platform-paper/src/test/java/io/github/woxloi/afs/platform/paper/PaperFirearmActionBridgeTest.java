package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import io.github.woxloi.afs.core.PerPlayerFirearmStateService;
import io.github.woxloi.afs.core.PlayerFirearmActionOutcome;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public final class PaperFirearmActionBridgeTest {
    private static final UUID KNOWN_PLAYER =
            UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID UNKNOWN_PLAYER =
            UUID.fromString("00000000-0000-0000-0000-000000000102");

    @Test
    void untaggedItemDoesNotCreatePlayerState() {
        PerPlayerFirearmStateService stateService =
                new PerPlayerFirearmStateService(configuration());
        PaperFirearmActionBridge bridge = new PaperFirearmActionBridge(
                stateService,
                ignored -> Optional.empty()
        );

        assertTrue(bridge.fire(KNOWN_PLAYER, null, 0).isEmpty());
        assertTrue(bridge.reload(KNOWN_PLAYER, null).isEmpty());
        assertTrue(stateService.existingStateForPlayer(KNOWN_PLAYER).isEmpty());
    }

    @Test
    void taggedItemDelegatesFireToKnownPlayerState() {
        PerPlayerFirearmStateService stateService =
                new PerPlayerFirearmStateService(configuration());
        stateService.stateForPlayer(KNOWN_PLAYER);
        PaperFirearmActionBridge bridge = new PaperFirearmActionBridge(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine"))
        );

        var result = bridge.fire(KNOWN_PLAYER, null, 0).orElseThrow();

        assertEquals(PlayerFirearmActionOutcome.FIRED, result.outcome());
        assertEquals(1, result.state().ammunition());
    }

    @Test
    void taggedItemExposesUnknownPlayerOutcome() {
        PerPlayerFirearmStateService stateService =
                new PerPlayerFirearmStateService(configuration());
        PaperFirearmActionBridge bridge = new PaperFirearmActionBridge(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine"))
        );

        var result = bridge.fire(UNKNOWN_PLAYER, null, 0).orElseThrow();

        assertEquals(PlayerFirearmActionOutcome.UNKNOWN_PLAYER, result.outcome());
        assertTrue(stateService.existingStateForPlayer(UNKNOWN_PLAYER).isEmpty());
    }

    @Test
    void taggedItemDelegatesReload() {
        PerPlayerFirearmStateService stateService =
                new PerPlayerFirearmStateService(configuration());
        stateService.stateForPlayer(KNOWN_PLAYER);
        stateService.fire(KNOWN_PLAYER, new FirearmId("carbine"), 0);
        PaperFirearmActionBridge bridge = new PaperFirearmActionBridge(
                stateService,
                ignored -> Optional.of(new FirearmId("carbine"))
        );

        var result = bridge.reload(KNOWN_PLAYER, null).orElseThrow();

        assertEquals(PlayerFirearmActionOutcome.RELOADED, result.outcome());
        assertEquals(2, result.state().ammunition());
    }

    private static AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(new FirearmDefinition(new FirearmId("carbine"), 10.0, 2))
        );
    }
}
