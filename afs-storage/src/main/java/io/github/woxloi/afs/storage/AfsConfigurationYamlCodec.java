package io.github.woxloi.afs.storage;

import io.github.woxloi.afs.core.AfsConfiguration;
import io.github.woxloi.afs.core.AfsSchemaVersion;
import io.github.woxloi.afs.core.FirearmDefinition;
import io.github.woxloi.afs.core.FirearmId;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * Reads and writes the versioned AFS YAML configuration document.
 */
public final class AfsConfigurationYamlCodec {
    private static final String CURRENT_SCHEMA_VERSION = "0.1";
    private static final BigInteger MAX_MAGAZINE_CAPACITY = BigInteger.valueOf(Integer.MAX_VALUE);
    private static final Set<String> ROOT_FIELDS = Set.of("schemaVersion", "firearms");
    private static final Set<String> FIREARM_FIELDS = Set.of(
            "id", "fireRatePerSecond", "magazineCapacity"
    );

    private final Yaml reader;
    private final Yaml writer;

    public AfsConfigurationYamlCodec() {
        LoaderOptions loaderOptions = new LoaderOptions();
        loaderOptions.setAllowDuplicateKeys(false);
        reader = new Yaml(new SafeConstructor(loaderOptions));

        DumperOptions dumperOptions = new DumperOptions();
        dumperOptions.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        dumperOptions.setPrettyFlow(true);
        dumperOptions.setIndent(2);
        writer = new Yaml(dumperOptions);
    }

    /**
     * Parses a complete YAML document into the immutable AFS model.
     *
     * @param yaml YAML document text
     * @return parsed configuration
     * @throws ConfigurationReadException when the document is malformed or invalid
     */
    public AfsConfiguration read(String yaml) {
        if (yaml == null) {
            throw invalid("Configuration text must not be null");
        }

        final Object document;
        try {
            document = reader.load(yaml);
        } catch (RuntimeException exception) {
            throw new ConfigurationReadException(
                    ConfigurationReadFailureKind.MALFORMED_YAML,
                    "Malformed YAML configuration",
                    exception
            );
        }

        try {
            return fromDocument(document);
        } catch (ConfigurationReadException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ConfigurationReadException(
                    ConfigurationReadFailureKind.INVALID_SCHEMA,
                    "Invalid AFS configuration: " + exception.getMessage(),
                    exception
            );
        }
    }

    /**
     * Serializes an AFS configuration using the documented field order.
     *
     * @param configuration configuration to serialize
     * @return YAML document text
     */
    public String write(AfsConfiguration configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("configuration must not be null");
        }

        Map<String, Object> document = new LinkedHashMap<>();
        requireSupportedSchemaVersion(configuration.schemaVersion().value());
        document.put("schemaVersion", configuration.schemaVersion().value());

        List<Map<String, Object>> firearms = new ArrayList<>();
        for (FirearmDefinition firearm : configuration.firearms()) {
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("id", firearm.id().value());
            values.put("fireRatePerSecond", firearm.fireRatePerSecond());
            values.put("magazineCapacity", firearm.magazineCapacity());
            firearms.add(values);
        }
        document.put("firearms", firearms);
        return writer.dump(document);
    }

    private static AfsConfiguration fromDocument(Object document) {
        Map<?, ?> root = requireMap(document, "root document");
        rejectUnknownFields(root, ROOT_FIELDS, "root");
        Object schemaVersion = required(root, "schemaVersion", "root");
        if (!(schemaVersion instanceof String value) || value.isBlank()) {
            throw invalid("root.schemaVersion must be a nonblank string");
        }
        if (!CURRENT_SCHEMA_VERSION.equals(value)) {
            throw unsupported("Unsupported AFS schema version: " + value);
        }
        Object firearms = required(root, "firearms", "root");
        if (!(firearms instanceof List<?> entries)) {
            throw invalid("root.firearms must be a list");
        }

        List<FirearmDefinition> definitions = new ArrayList<>();
        for (int index = 0; index < entries.size(); index++) {
            definitions.add(readFirearm(entries.get(index), index));
        }
        return new AfsConfiguration(new AfsSchemaVersion(value), definitions);
    }

    private static FirearmDefinition readFirearm(Object value, int index) {
        String path = "root.firearms[" + index + "]";
        Map<?, ?> firearm = requireMap(value, path);
        rejectUnknownFields(firearm, FIREARM_FIELDS, path);
        Object id = required(firearm, "id", path);
        Object fireRate = required(firearm, "fireRatePerSecond", path);
        Object magazineCapacity = required(firearm, "magazineCapacity", path);
        if (!(id instanceof String identifier) || identifier.isBlank()) {
            throw invalid(path + ".id must be a nonblank string");
        }
        if (!(fireRate instanceof Number rate)) {
            throw invalid(path + ".fireRatePerSecond must be a number");
        }
        int capacity = readMagazineCapacity(magazineCapacity, path);
        try {
            return new FirearmDefinition(
                    new FirearmId(identifier),
                    rate.doubleValue(),
                    capacity
            );
        } catch (RuntimeException exception) {
            throw invalid(path + " is invalid: " + exception.getMessage(), exception);
        }
    }

    private static void requireSupportedSchemaVersion(String schemaVersion) {
        if (!CURRENT_SCHEMA_VERSION.equals(schemaVersion)) {
            throw new IllegalArgumentException("Unsupported AFS schema version: " + schemaVersion);
        }
    }

    private static int readMagazineCapacity(Object value, String path) {
        if (!(value instanceof Number number)) {
            throw invalid(path + ".magazineCapacity must be a positive integer within the Java int range");
        }

        try {
            BigInteger integer = new BigDecimal(number.toString()).toBigIntegerExact();
            if (integer.signum() <= 0 || integer.compareTo(MAX_MAGAZINE_CAPACITY) > 0) {
                throw invalid(
                        path + ".magazineCapacity must be a positive integer within the Java int range"
                );
            }
            return integer.intValueExact();
        } catch (NumberFormatException | ArithmeticException exception) {
            throw invalid(
                    path + ".magazineCapacity must be a positive integer within the Java int range",
                    exception
            );
        }
    }

    private static Object required(Map<?, ?> values, String field, String path) {
        if (!values.containsKey(field) || values.get(field) == null) {
            throw invalid(path + "." + field + " is required");
        }
        return values.get(field);
    }

    private static Map<?, ?> requireMap(Object value, String path) {
        if (!(value instanceof Map<?, ?> map)) {
            throw invalid(path + " must be a mapping");
        }
        return map;
    }

    private static void rejectUnknownFields(Map<?, ?> values, Set<String> allowed, String path) {
        for (Object key : values.keySet()) {
            if (!(key instanceof String field)) {
                throw invalid(path + " contains a non-string field name");
            }
            if (!allowed.contains(field)) {
                throw new ConfigurationReadException(
                        ConfigurationReadFailureKind.UNKNOWN_FIELD,
                        "Unknown field: " + path + "." + field
                );
            }
        }
    }

    private static ConfigurationReadException unsupported(String message) {
        return new ConfigurationReadException(
                ConfigurationReadFailureKind.UNSUPPORTED_SCHEMA,
                message
        );
    }

    private static ConfigurationReadException invalid(String message) {
        return new ConfigurationReadException(ConfigurationReadFailureKind.INVALID_SCHEMA, message);
    }

    private static ConfigurationReadException invalid(String message, Throwable cause) {
        return new ConfigurationReadException(
                ConfigurationReadFailureKind.INVALID_SCHEMA,
                message,
                cause
        );
    }
}
