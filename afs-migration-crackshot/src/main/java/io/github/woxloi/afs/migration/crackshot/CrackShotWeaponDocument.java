package io.github.woxloi.afs.migration.crackshot;

import java.util.Map;
import java.util.Objects;

/**
 * Immutable source document for one CrackShot weapon.
 *
 * @param id source weapon key as written in the document
 * @param fields all nested source fields, including fields not yet understood
 */
public record CrackShotWeaponDocument(String id, Map<String, Object> fields) {
    public CrackShotWeaponDocument {
        requireText(id, "id");
        fields = ImmutableSourceValues.copyMap(Objects.requireNonNull(fields, "fields"));
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
