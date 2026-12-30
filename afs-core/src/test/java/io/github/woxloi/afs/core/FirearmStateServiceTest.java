package io.github.woxloi.afs.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

public final class FirearmStateServiceTest {

    @Test
    void initializesEveryConfiguredFirearmAtFullCapacity() {
        FirearmStateService service = new FirearmStateService(configuration());

        assertEquals(2, service.snapshot().size());
        assertEquals(
                2,
                service.state(new FirearmId("carbine")).orElseThrow().ammunition()
        );
        assertEquals(
                1,
                service.state(new FirearmId("pistol")).orElseThrow().ammunition()
        );
    }

    @Test
    void firingConsumesAmmunitionAndAdvancesTheCooldown() {
        FirearmStateService service = new FirearmStateService(configuration());

        FirearmActionResult fired = service.fire(new FirearmId("carbine"), 0);

        assertEquals(FirearmActionOutcome.FIRED, fired.outcome());
        assertEquals(1, fired.state().ammunition());
        assertEquals(100_000_000L, fired.state().nextAllowedShotNanos());
    }

    @Test
    void cooldownLeavesStateUnchangedUntilTheBoundary() {
        FirearmStateService service = new FirearmStateService(configuration());
        FirearmId carbine = new FirearmId("carbine");
        FirearmRuntimeState fired = service.fire(carbine, 0).state();

        FirearmActionResult cooldown = service.fire(carbine, 99_999_999L);

        assertEquals(FirearmActionOutcome.COOLDOWN, cooldown.outcome());
        assertEquals(fired, cooldown.state());
        assertEquals(FirearmActionOutcome.FIRED, service.fire(carbine, 100_000_000L).outcome());
    }

    @Test
    void emptyMagazineLeavesStateUnchanged() {
        FirearmStateService service = new FirearmStateService(configuration());
        FirearmId pistol = new FirearmId("pistol");
        service.fire(pistol, 0);

        FirearmActionResult empty = service.fire(pistol, 200_000_000L);

        assertEquals(FirearmActionOutcome.EMPTY_MAGAZINE, empty.outcome());
        assertEquals(0, empty.state().ammunition());
        assertEquals(200_000_000L, empty.state().nextAllowedShotNanos());
    }

    @Test
    void reloadRestoresCapacityAndClearsCooldown() {
        FirearmStateService service = new FirearmStateService(configuration());
        FirearmId carbine = new FirearmId("carbine");
        service.fire(carbine, 0);

        FirearmActionResult reloaded = service.reload(carbine);

        assertEquals(FirearmActionOutcome.RELOADED, reloaded.outcome());
        assertEquals(2, reloaded.state().ammunition());
        assertEquals(0, reloaded.state().nextAllowedShotNanos());
        assertEquals(FirearmActionOutcome.FIRED, service.fire(carbine, 0).outcome());
    }

    @Test
    void unknownFirearmDoesNotChangeOtherState() {
        FirearmStateService service = new FirearmStateService(configuration());
        var before = service.snapshot();

        FirearmActionResult fired = service.fire(new FirearmId("unknown"), 0);
        FirearmActionResult reloaded = service.reload(new FirearmId("unknown"));

        assertEquals(FirearmActionOutcome.UNKNOWN_FIREARM, fired.outcome());
        assertEquals(FirearmActionOutcome.UNKNOWN_FIREARM, reloaded.outcome());
        assertNull(fired.state());
        assertNull(reloaded.state());
        assertEquals(before, service.snapshot());
    }

    @Test
    void multipleFirearmsMaintainIndependentState() {
        FirearmStateService service = new FirearmStateService(configuration());

        service.fire(new FirearmId("carbine"), 0);

        assertEquals(
                1,
                service.state(new FirearmId("carbine")).orElseThrow().ammunition()
        );
        assertEquals(
                1,
                service.state(new FirearmId("pistol")).orElseThrow().ammunition()
        );
        assertEquals(
                FirearmActionOutcome.FIRED,
                service.fire(new FirearmId("pistol"), 0).outcome()
        );
    }

    @Test
    void rejectsNegativeTimestamps() {
        FirearmStateService service = new FirearmStateService(configuration());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.fire(new FirearmId("carbine"), -1)
        );
    }

    @Test
    void transitionsAreDeterministicForEqualInputs() {
        FirearmStateService first = new FirearmStateService(configuration());
        FirearmStateService second = new FirearmStateService(configuration());
        FirearmId carbine = new FirearmId("carbine");

        assertEquals(first.fire(carbine, 0), second.fire(carbine, 0));
        assertEquals(first.fire(carbine, 100_000_000L), second.fire(carbine, 100_000_000L));
        assertEquals(first.snapshot(), second.snapshot());
    }

    @Test
    void rejectsInvalidRuntimeStateValues() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmRuntimeState(new FirearmId("carbine"), -1, 0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmRuntimeState(new FirearmId("carbine"), 1, -1)
        );
    }

    private static AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        new FirearmDefinition(new FirearmId("carbine"), 10.0, 2),
                        new FirearmDefinition(new FirearmId("pistol"), 5.0, 1)
                )
        );
    }
}
