package io.github.woxloi.afs.storage;

import io.github.woxloi.afs.core.AfsConfiguration;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

/**
 * Reads and writes one AFS YAML configuration file without platform runtime behavior.
 */
public final class AfsConfigurationFileStore {
    private final AfsConfigurationYamlCodec codec;

    /**
     * Creates a file store backed by the standard AFS YAML codec.
     */
    public AfsConfigurationFileStore() {
        this(new AfsConfigurationYamlCodec());
    }

    AfsConfigurationFileStore(AfsConfigurationYamlCodec codec) {
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    /**
     * Reads and validates one UTF-8 YAML configuration file.
     *
     * @param path file to read
     * @return parsed AFS configuration
     * @throws IOException when the file cannot be read
     * @throws ConfigurationReadException when the file content is invalid
     */
    public AfsConfiguration read(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        return codec.read(Files.readString(path, StandardCharsets.UTF_8));
    }

    /**
     * Validates and replaces one UTF-8 YAML configuration file.
     *
     * <p>The YAML is serialized and validated before the target file is opened.
     * Parent directories are not created implicitly.</p>
     *
     * @param path file to replace
     * @param configuration configuration to validate and write
     * @throws IOException when the file cannot be written
     * @throws IllegalArgumentException when the configuration is invalid
     */
    public void write(Path path, AfsConfiguration configuration) throws IOException {
        Objects.requireNonNull(path, "path");
        String yaml = codec.write(configuration);
        Files.writeString(
                path,
                yaml,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }
}
