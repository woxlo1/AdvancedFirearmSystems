package io.github.woxloi.afs.platform.paper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.FirearmId;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.Test;

public final class PaperFirearmItemIdentityTest {

    @Test
    void writesAndReadsAValidPdcIdentity() {
        PaperFirearmItemIdentity identity = identity();
        PersistentDataContainer container = container();

        identity.write(container, new FirearmId("carbine"));

        assertEquals(
                Optional.of(new FirearmId("carbine")),
                identity.read(container)
        );
    }

    @Test
    void treatsWrongPdcTypeAsMissing() {
        PaperFirearmItemIdentity identity = identity();
        PersistentDataContainer container = container();
        container.set(identity.key(), PersistentDataType.INTEGER, 7);

        assertTrue(identity.read(container).isEmpty());
    }

    @Test
    void treatsMalformedValuesAsMissing() {
        for (String value : new String[] {null, "", " ", "Carbine", "bad-id"}) {
            assertTrue(PaperFirearmItemIdentity.parseFirearmId(value).isEmpty());
        }
    }

    @Test
    void usesTheStablePdcKeyName() {
        assertEquals("firearm_id", PaperFirearmItemIdentity.FIREARM_ID_KEY);
    }

    private static PaperFirearmItemIdentity identity() {
        return new PaperFirearmItemIdentity(new NamespacedKey("afstest", "firearm_id"));
    }

    private static PersistentDataContainer container() {
        Map<NamespacedKey, StoredValue> values = new HashMap<>();
        return (PersistentDataContainer) Proxy.newProxyInstance(
                PersistentDataContainer.class.getClassLoader(),
                new Class<?>[] {PersistentDataContainer.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "set" -> {
                        values.put(
                                (NamespacedKey) arguments[0],
                                new StoredValue(
                                        (PersistentDataType<?, ?>) arguments[1],
                                        arguments[2]
                                )
                        );
                        yield null;
                    }
                    case "get" -> {
                        StoredValue stored = values.get(arguments[0]);
                        yield stored != null
                                && stored.type().equals(arguments[1])
                                ? stored.value()
                                : null;
                    }
                    case "has" -> {
                        StoredValue stored = values.get(arguments[0]);
                        yield stored != null
                                && (arguments.length < 2
                                || stored.type().equals(arguments[1]));
                    }
                    case "remove" -> {
                        values.remove(arguments[0]);
                        yield null;
                    }
                    case "getKeys" -> Set.copyOf(values.keySet());
                    default -> throw new UnsupportedOperationException(
                            "Unsupported test PDC method: " + method.getName()
                    );
                }
        );
    }

    private record StoredValue(PersistentDataType<?, ?> type, Object value) {
    }
}
