package io.github.woxloi.afs.migration.crackshot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Uses synthetic source documents; these tests are not compatibility fixtures.
 */
public final class CrackShotDocumentParserTest {
    private final CrackShotDocumentParser parser = new CrackShotDocumentParser();

    @Test
    void preservesWeaponOrderAndNestedUnknownFields() {
        CrackShotDocument document = parser.parse("""
                Carbine:
                  Item_Information:
                    Item_Type: 258
                  Future_Module:
                    Unknown_Value: true
                Pistol:
                  Shooting:
                    Projectile_Damage: 5
                """);

        assertEquals("CrackShot", document.source().pluginId());
        assertEquals("Unknown", document.source().versionScope());
        assertEquals(List.of("Carbine", "Pistol"), document.weapons().stream()
                .map(CrackShotWeaponDocument::id)
                .toList());
        Map<?, ?> futureModule = (Map<?, ?>) document.weapons().getFirst().fields()
                .get("Future_Module");
        assertEquals(true, futureModule.get("Unknown_Value"));
    }

    @Test
    void returnsImmutableSourceData() {
        CrackShotDocument document = parser.parse("""
                Carbine:
                  Shooting:
                    Projectile_Damage: 5
                """);

        assertThrows(
                UnsupportedOperationException.class,
                () -> document.weapons().add(null)
        );
        @SuppressWarnings("unchecked")
        Map<String, Object> shooting = (Map<String, Object>) document.weapons().getFirst()
                .fields().get("Shooting");
        assertThrows(
                UnsupportedOperationException.class,
                () -> shooting.put("Projectile_Speed", 20)
        );
    }

    @Test
    void distinguishesMalformedYaml() {
        CrackShotDocumentReadException exception = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("Carbine: [unterminated")
        );

        assertEquals(CrackShotDocumentReadFailureKind.MALFORMED_YAML, exception.kind());
    }

    @Test
    void rejectsNonMappingRoot() {
        CrackShotDocumentReadException exception = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("- Carbine")
        );

        assertEquals(CrackShotDocumentReadFailureKind.INVALID_STRUCTURE, exception.kind());
        assertEquals(
                "CrackShot root document must be a mapping of weapon IDs",
                exception.getMessage()
        );
    }

    @Test
    void rejectsInvalidWeaponKeysAndBodies() {
        CrackShotDocumentReadException nonStringId = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("1:\n  Shooting: {}\n")
        );
        assertEquals(CrackShotDocumentReadFailureKind.INVALID_STRUCTURE, nonStringId.kind());

        CrackShotDocumentReadException nonMappingBody = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("Carbine: true\n")
        );
        assertEquals(CrackShotDocumentReadFailureKind.INVALID_STRUCTURE, nonMappingBody.kind());
        assertEquals(
                "CrackShot weapon 'Carbine' must contain a mapping",
                nonMappingBody.getMessage()
        );
    }

    @Test
    void wrapsNestedNonStringFieldNamesAsInvalidStructure() {
        CrackShotDocumentReadException exception = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("""
                        Carbine:
                          Shooting:
                            1: value
                        """)
        );

        assertEquals(CrackShotDocumentReadFailureKind.INVALID_STRUCTURE, exception.kind());
        assertEquals(
                "CrackShot weapon 'Carbine' contains invalid nested values",
                exception.getMessage()
        );
        assertEquals(IllegalArgumentException.class, exception.getCause().getClass());
        assertEquals(
                "Source field names must be nonblank strings",
                exception.getCause().getMessage()
        );
    }

    @Test
    void wrapsUnsupportedNestedScalarTypesAsInvalidStructure() {
        CrackShotDocumentReadException exception = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("""
                        Carbine:
                          Shooting:
                            Launch_Date: 2026-12-30
                        """)
        );

        assertEquals(CrackShotDocumentReadFailureKind.INVALID_STRUCTURE, exception.kind());
        assertEquals(
                "CrackShot weapon 'Carbine' contains invalid nested values",
                exception.getMessage()
        );
        assertEquals(IllegalArgumentException.class, exception.getCause().getClass());
    }

    @Test
    void rejectsDuplicateYamlKeys() {
        CrackShotDocumentReadException exception = assertThrows(
                CrackShotDocumentReadException.class,
                () -> parser.parse("""
                        Carbine:
                          Shooting: {}
                        Carbine:
                          Reload: {}
                        """)
        );

        assertEquals(CrackShotDocumentReadFailureKind.MALFORMED_YAML, exception.kind());
    }
}
