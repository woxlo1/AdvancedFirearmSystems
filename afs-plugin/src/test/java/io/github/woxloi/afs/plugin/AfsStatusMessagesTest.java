package io.github.woxloi.afs.plugin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

public final class AfsStatusMessagesTest {
    @Test
    void formatsEnglishMessages() {
        AfsStatusMessages messages = new AfsStatusMessages(Locale.ENGLISH);

        assertEquals("Usage: /afs status", messages.usage());
        assertEquals(
                "AFS configuration loaded: schema 0.1, firearms: 2.",
                messages.status(configuration())
        );
        assertEquals(
                "You do not have permission to use this command.",
                messages.noPermission()
        );
        assertEquals("Usage: /afs reload", messages.reloadUsage());
        assertEquals(
                "AFS configuration reloaded: schema 0.1, firearms: 2.",
                messages.reloadSuccess(configuration())
        );
        assertEquals(
                "AFS configuration reload failed; the previous configuration remains active.",
                messages.reloadFailure()
        );
    }

    @Test
    void formatsJapaneseMessages() {
        AfsStatusMessages messages = new AfsStatusMessages(Locale.JAPANESE);

        assertEquals("使用方法: /afs status", messages.usage());
        assertEquals(
                "AFS設定を読み込みました: スキーマ 0.1、銃器数: 2。",
                messages.status(configuration())
        );
        assertEquals(
                "このコマンドを使用する権限がありません。",
                messages.noPermission()
        );
        assertEquals("使用方法: /afs reload", messages.reloadUsage());
        assertEquals(
                "AFS設定を再読み込みしました: スキーマ 0.1、銃器数: 2。",
                messages.reloadSuccess(configuration())
        );
        assertEquals(
                "AFS設定の再読み込みに失敗しました。以前の設定を維持しています。",
                messages.reloadFailure()
        );
    }

    @Test
    void fallsBackToEnglishForUnsupportedLocale() {
        AfsStatusMessages messages = new AfsStatusMessages(Locale.GERMAN);

        assertEquals("Usage: /afs status", messages.usage());
        assertEquals(
                "AFS configuration loaded: schema 0.1, firearms: 2.",
                messages.status(configuration())
        );
        assertEquals(
                "You do not have permission to use this command.",
                messages.noPermission()
        );
        assertEquals("Usage: /afs reload", messages.reloadUsage());
        assertEquals(
                "AFS configuration reloaded: schema 0.1, firearms: 2.",
                messages.reloadSuccess(configuration())
        );
        assertEquals(
                "AFS configuration reload failed; the previous configuration remains active.",
                messages.reloadFailure()
        );
    }

    private static AfsConfiguration configuration() {
        return new AfsConfiguration(
                new AfsSchemaVersion("0.1"),
                List.of(
                        new FirearmDefinition(new FirearmId("carbine"), 10.0, 30),
                        new FirearmDefinition(new FirearmId("pistol"), 3.5, 12)
                )
        );
    }
}
