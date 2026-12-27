package io.github.woxloi.afs.migration.crackshot;

import java.util.Objects;

/**
 * Reports why a CrackShot source document could not be inspected.
 */
public final class CrackShotDocumentReadException extends RuntimeException {
    private final CrackShotDocumentReadFailureKind kind;

    public CrackShotDocumentReadException(
            CrackShotDocumentReadFailureKind kind,
            String message
    ) {
        super(message);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public CrackShotDocumentReadException(
            CrackShotDocumentReadFailureKind kind,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.kind = Objects.requireNonNull(kind, "kind");
    }

    public CrackShotDocumentReadFailureKind kind() {
        return kind;
    }
}
