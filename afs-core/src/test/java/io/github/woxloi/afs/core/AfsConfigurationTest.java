package io.github.woxloi.afs.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public final class AfsConfigurationTest {

    @Test
    void acceptsEmptyConfiguration() {
        AfsConfiguration configuration = new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of()
        );

        assertEquals("0.1", configuration.schemaVersion().value());
        assertEquals(List.of(), configuration.firearms());
    }

    @Test
    void preservesFirearmOrder() {
        FirearmDefinition first = firearm("carbine");
        FirearmDefinition second = firearm("pistol");

        AfsConfiguration configuration = new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(first, second)
        );

        assertEquals(List.of(first, second), configuration.firearms());
    }

    @Test
    void rejectsDuplicateFirearmIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AfsConfiguration(
                        new AfsSchemaVersion("0.1"),
                        List.of(firearm("carbine"), firearm("carbine"))
                )
        );
    }

    @Test
    void rejectsBlankSchemaVersion() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AfsSchemaVersion(" ")
        );
    }

    @Test
    void copiesFirearmList() {
        List<FirearmDefinition> firearms = new ArrayList<>();
        firearms.add(firearm("carbine"));

        AfsConfiguration configuration = new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                firearms
        );
        firearms.clear();

        assertEquals(1, configuration.firearms().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> configuration.firearms().add(firearm("pistol"))
        );
    }

    private static FirearmDefinition firearm(String id) {
        return new FirearmDefinition(new FirearmId(id), 10.0, 30);
    }
}
