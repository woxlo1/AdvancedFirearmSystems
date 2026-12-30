package io.github.woxloi.afs.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

public final class AfsStatusCommandTest {

    @Test
    void deniesReloadBeforeCallingTheReloader() {
        List<String> messages = new ArrayList<>();
        boolean[] called = {false};
        AfsStatusCommand command = new AfsStatusCommand(
                this::configuration,
                () -> {
                    called[0] = true;
                    return configuration();
                }
        );

        boolean handled = command.onCommand(
                sender(Set.of(), messages),
                null,
                "afs",
                new String[]{"reload"}
        );

        assertTrue(handled);
        assertFalse(called[0]);
        assertEquals(
                "You do not have permission to use this command.",
                messages.getFirst()
        );
    }

    @Test
    void reportsSuccessfulReload() {
        List<String> messages = new ArrayList<>();
        int[] calls = {0};
        AfsStatusCommand command = new AfsStatusCommand(
                this::configuration,
                () -> {
                    calls[0]++;
                    return configuration();
                }
        );

        boolean handled = command.onCommand(
                sender(Set.of(AfsStatusCommand.RELOAD_PERMISSION), messages),
                null,
                "afs",
                new String[]{"reload"}
        );

        assertTrue(handled);
        assertEquals(1, calls[0]);
        assertEquals(
                "AFS configuration reloaded: schema 0.1, firearms: 2.",
                messages.getFirst()
        );
    }

    @Test
    void reportsReloadFailureWithoutExposingTheException() {
        List<String> messages = new ArrayList<>();
        AfsStatusCommand command = new AfsStatusCommand(
                this::configuration,
                () -> {
                    throw new IOException("private path");
                }
        );

        boolean handled = command.onCommand(
                sender(Set.of(AfsStatusCommand.RELOAD_PERMISSION), messages),
                null,
                "afs",
                new String[]{"reload"}
        );

        assertTrue(handled);
        assertEquals(
                "AFS configuration reload failed; the previous configuration remains active.",
                messages.getFirst()
        );
    }

    @Test
    void reportsReloadUsageForExtraArgumentsWithoutCallingTheReloader() {
        List<String> messages = new ArrayList<>();
        boolean[] called = {false};
        AfsStatusCommand command = new AfsStatusCommand(
                this::configuration,
                () -> {
                    called[0] = true;
                    return configuration();
                }
        );

        boolean handled = command.onCommand(
                sender(Set.of(AfsStatusCommand.RELOAD_PERMISSION), messages),
                null,
                "afs",
                new String[]{"reload", "extra"}
        );

        assertTrue(handled);
        assertFalse(called[0]);
        assertEquals("Usage: /afs reload", messages.getFirst());
    }

    @Test
    void keepsStatusPermissionAndFormattingSeparateFromReload() {
        List<String> messages = new ArrayList<>();
        boolean[] reloadCalled = {false};
        AfsStatusCommand command = new AfsStatusCommand(
                this::configuration,
                () -> {
                    reloadCalled[0] = true;
                    return configuration();
                }
        );

        boolean handled = command.onCommand(
                sender(Set.of(AfsStatusCommand.STATUS_PERMISSION), messages),
                null,
                "afs",
                new String[]{"status"}
        );

        assertTrue(handled);
        assertFalse(reloadCalled[0]);
        assertEquals(
                "AFS configuration loaded: schema 0.1, firearms: 2.",
                messages.getFirst()
        );
    }

    private static CommandSender sender(Set<String> permissions, List<String> messages) {
        return (CommandSender) Proxy.newProxyInstance(
                CommandSender.class.getClassLoader(),
                new Class<?>[]{CommandSender.class},
                (proxy, method, args) -> {
                    if ("hasPermission".equals(method.getName())) {
                        return permissions.contains(args[0]);
                    }
                    if ("sendMessage".equals(method.getName()) && args != null) {
                        messages.add((String) args[0]);
                        return null;
                    }
                    if (method.getReturnType() == boolean.class) {
                        return false;
                    }
                    if (method.getReturnType() == int.class) {
                        return 0;
                    }
                    if (method.getReturnType() == long.class) {
                        return 0L;
                    }
                    if (method.getReturnType() == float.class) {
                        return 0F;
                    }
                    if (method.getReturnType() == double.class) {
                        return 0D;
                    }
                    if (method.getReturnType() == short.class) {
                        return (short) 0;
                    }
                    if (method.getReturnType() == byte.class) {
                        return (byte) 0;
                    }
                    if (method.getReturnType() == char.class) {
                        return (char) 0;
                    }
                    return null;
                }
        );
    }

    private AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        new FirearmDefinition(new FirearmId("carbine"), 10.0, 30),
                        new FirearmDefinition(new FirearmId("pistol"), 3.5, 12)
                )
        );
    }
}
