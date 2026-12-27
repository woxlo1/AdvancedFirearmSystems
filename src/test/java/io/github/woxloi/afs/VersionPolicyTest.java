package io.github.woxloi.afs;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public final class VersionPolicyTest {

    @Test
    void projectVersionUsesSemanticVersioningWithOptionalPrerelease() {
        String version = System.getProperty("afs.projectVersion");
        assertTrue(
                version.matches("\\d+\\.\\d+\\.\\d+(?:-[0-9A-Za-z.-]+)?"),
                () -> "Unexpected project version: " + version
        );
    }
}
