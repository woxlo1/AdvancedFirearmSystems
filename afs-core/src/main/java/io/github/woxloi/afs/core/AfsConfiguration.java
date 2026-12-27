package io.github.woxloi.afs.core;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable in-memory AFS configuration document.
 *
 * @param schemaVersion target AFS configuration schema version
 * @param firearms ordered firearm definitions
 */
public record AfsConfiguration(
        AfsSchemaVersion schemaVersion,
        List<FirearmDefinition> firearms
) {
    public AfsConfiguration {
        Objects.requireNonNull(schemaVersion, "schemaVersion");
        Objects.requireNonNull(firearms, "firearms");
        firearms = List.copyOf(firearms);
        Set<FirearmId> identifiers = new HashSet<>();
        for (FirearmDefinition firearm : firearms) {
            Objects.requireNonNull(firearm, "firearms entry");
            if (!identifiers.add(firearm.id())) {
                throw new IllegalArgumentException(
                        "Duplicate firearm identifier: " + firearm.id().value()
                );
            }
        }
    }
}
