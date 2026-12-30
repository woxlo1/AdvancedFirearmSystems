package io.github.woxloi.afs.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.util.List;
import org.junit.jupiter.api.Test;

public final class AfsStatusMessagesTest {
    @Test
    void formatsUsageMessage() {
        assertEquals("Usage: /afs status", AfsStatusMessages.usage());
    }

    @Test
    void formatsSchemaAndFirearmCount() {
        AfsConfiguration configuration = new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        new FirearmDefinition(new FirearmId("carbine"), 10.0, 30),
                        new FirearmDefinition(new FirearmId("pistol"), 3.5, 12)
                )
        );

        assertEquals(
                "AFS configuration loaded: schema 0.1, firearms: 2.",
                AfsStatusMessages.status(configuration)
        );
    }
}
