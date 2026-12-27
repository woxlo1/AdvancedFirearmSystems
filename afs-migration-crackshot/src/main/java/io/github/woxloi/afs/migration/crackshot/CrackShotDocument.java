package io.github.woxloi.afs.migration.crackshot;

import io.github.woxloi.afs.migration.api.MigrationSource;
import java.util.List;
import java.util.Objects;

/**
 * Immutable CrackShot source document prepared for later reporting or conversion.
 *
 * @param source source identity; the parser uses an explicit Unknown version scope
 * @param weapons source weapons in document order
 */
public record CrackShotDocument(MigrationSource source, List<CrackShotWeaponDocument> weapons) {
    public CrackShotDocument {
        Objects.requireNonNull(source, "source");
        weapons = List.copyOf(Objects.requireNonNull(weapons, "weapons"));
    }
}
