package io.github.woxloi.afs.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public final class FirearmDefinitionTest {

    @Test
    void acceptsValidDefinition() {
        FirearmDefinition definition = new FirearmDefinition(
                new FirearmId("carbine"),
                10.0,
                30
        );

        assertEquals("carbine", definition.id().value());
        assertEquals(10.0, definition.fireRatePerSecond());
        assertEquals(30, definition.magazineCapacity());
    }

    @Test
    void rejectsInvalidIdentifier() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmDefinition(new FirearmId("Carbine"), 10.0, 30)
        );
    }

    @Test
    void rejectsNonPositiveOrNonFiniteFireRate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmDefinition(new FirearmId("carbine"), 0.0, 30)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmDefinition(new FirearmId("carbine"), Double.NaN, 30)
        );
    }

    @Test
    void rejectsNonPositiveMagazineCapacity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FirearmDefinition(new FirearmId("carbine"), 10.0, 0)
        );
    }
}
