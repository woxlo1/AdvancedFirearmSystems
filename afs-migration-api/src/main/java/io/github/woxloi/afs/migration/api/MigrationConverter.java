package io.github.woxloi.afs.migration.api;

/**
 * Paper-independent boundary for a source-plugin configuration converter.
 *
 * @param <S> source-document type accepted by the converter
 */
@FunctionalInterface
public interface MigrationConverter<S> {

    /**
     * Converts one source document into an evidence-preserving migration report.
     *
     * <p>The returned report must keep unresolved, unsupported, approximate, and
     * user-input-required outcomes explicit. This contract does not imply that
     * the source plugin or any target platform is supported at runtime.</p>
     *
     * @param sourceDocument source document already provided to the converter
     * @return migration report for the source document
     */
    MigrationReport convert(S sourceDocument);
}
