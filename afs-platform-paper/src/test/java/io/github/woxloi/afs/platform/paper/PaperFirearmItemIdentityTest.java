package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.FirearmId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public final class PaperFirearmItemIdentityTest {

    @Test
    void parsesValidFirearmIdentity() {
        assertEquals(
                Optional.of(new FirearmId("carbine")),
                PaperFirearmItemIdentity.parseFirearmId("carbine")
        );
    }

    @Test
    void rejectsMissingAndMalformedIdentityValues() {
        for (String value : List.of(null, "", " ", "Carbine", "bad-id")) {
            assertTrue(PaperFirearmItemIdentity.parseFirearmId(value).isEmpty());
        }
    }

    @Test
    void usesTheStablePdcKeyName() {
        assertEquals("firearm_id", PaperFirearmItemIdentity.FIREARM_ID_KEY);
    }
}
