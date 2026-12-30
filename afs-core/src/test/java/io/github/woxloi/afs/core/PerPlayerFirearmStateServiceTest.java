package io.github.woxloi.afs.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

public final class PerPlayerFirearmStateServiceTest {
    private static final UUID FIRST_PLAYER =
            UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND_PLAYER =
            UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void initializesIndependentFullMagazineStatePerPlayer() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());

        FirearmStateService first = service.stateForPlayer(FIRST_PLAYER);
        FirearmStateService second = service.stateForPlayer(SECOND_PLAYER);

        assertNotSame(first, second);
        assertSame(first, service.stateForPlayer(FIRST_PLAYER));
        assertEquals(
                2,
                service.snapshotForPlayer(FIRST_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
        assertEquals(
                2,
                service.snapshotForPlayer(SECOND_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void firingOnePlayerDoesNotMutateAnotherPlayer() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);
        service.stateForPlayer(SECOND_PLAYER);

        PlayerFirearmActionResult result =
                service.fire(FIRST_PLAYER, new FirearmId("carbine"), 0);

        assertEquals(PlayerFirearmActionOutcome.FIRED, result.outcome());
        assertEquals(
                1,
                service.snapshotForPlayer(FIRST_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
        assertEquals(
                2,
                service.snapshotForPlayer(SECOND_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void reloadOnePlayerDoesNotMutateAnotherPlayer() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);
        service.stateForPlayer(SECOND_PLAYER);
        service.fire(FIRST_PLAYER, new FirearmId("carbine"), 0);

        PlayerFirearmActionResult result =
                service.reload(FIRST_PLAYER, new FirearmId("carbine"));

        assertEquals(PlayerFirearmActionOutcome.RELOADED, result.outcome());
        assertEquals(
                2,
                service.snapshotForPlayer(FIRST_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
        assertEquals(
                2,
                service.snapshotForPlayer(SECOND_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void unknownPlayerOperationsLeaveKnownStateUnchanged() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);
        var before = service.snapshot();

        PlayerFirearmActionResult fired =
                service.fire(SECOND_PLAYER, new FirearmId("carbine"), 0);
        PlayerFirearmActionResult reloaded =
                service.reload(SECOND_PLAYER, new FirearmId("carbine"));

        assertEquals(PlayerFirearmActionOutcome.UNKNOWN_PLAYER, fired.outcome());
        assertEquals(PlayerFirearmActionOutcome.UNKNOWN_PLAYER, reloaded.outcome());
        assertEquals(before, service.snapshot());
        assertTrue(service.existingStateForPlayer(SECOND_PLAYER).isEmpty());
    }

    @Test
    void unknownFirearmIsExplicitForKnownPlayer() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);

        PlayerFirearmActionResult result =
                service.fire(FIRST_PLAYER, new FirearmId("unknown"), 0);

        assertEquals(PlayerFirearmActionOutcome.UNKNOWN_FIREARM, result.outcome());
        assertEquals(beforeSnapshot(service), service.snapshot());
    }

    @Test
    void removalReleasesStateAndNextAccessStartsFresh() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        FirearmStateService first = service.stateForPlayer(FIRST_PLAYER);
        service.fire(FIRST_PLAYER, new FirearmId("carbine"), 0);

        assertTrue(service.removePlayer(FIRST_PLAYER));
        assertFalse(service.removePlayer(FIRST_PLAYER));
        assertTrue(service.existingStateForPlayer(FIRST_PLAYER).isEmpty());

        FirearmStateService replacement = service.stateForPlayer(FIRST_PLAYER);
        assertNotSame(first, replacement);
        assertEquals(
                2,
                service.snapshotForPlayer(FIRST_PLAYER)
                        .orElseThrow()
                        .get(new FirearmId("carbine"))
                        .ammunition()
        );
    }

    @Test
    void snapshotsAreDefensive() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);

        var snapshot = service.snapshot();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.get(FIRST_PLAYER).clear()
        );
        assertEquals(1, service.snapshot().size());
    }

    @Test
    void rejectsNegativeTimestampForKnownPlayer() {
        PerPlayerFirearmStateService service =
                new PerPlayerFirearmStateService(configuration());
        service.stateForPlayer(FIRST_PLAYER);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.fire(FIRST_PLAYER, new FirearmId("carbine"), -1)
        );
    }

    private static MapSnapshot beforeSnapshot(PerPlayerFirearmStateService service) {
        return new MapSnapshot(service.snapshot());
    }

    private record MapSnapshot(
            java.util.Map<UUID, java.util.Map<FirearmId, FirearmRuntimeState>> value
    ) {
    }

    private static AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(new FirearmDefinition(new FirearmId("carbine"), 10.0, 2))
        );
    }
}
