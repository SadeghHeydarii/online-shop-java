package org.example.service.port;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import org.example.exception.DataAccessException;

/**
 * Outbound persistence port for expiring single-use password recovery tokens.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface PasswordResetRepository {

    /**
     * Immutable value record capturing a hashed recovery code and its expiration timestamp.
     *
     * @param tokenHash cryptographic hash of the recovery code
     * @param expiresAt expiration timestamp
     */
    record ResetToken(String tokenHash, LocalDateTime expiresAt) {
        public ResetToken {
            if (tokenHash == null || tokenHash.isBlank()) {
                throw new IllegalArgumentException("tokenHash cannot be null or blank");
            }
            Objects.requireNonNull(expiresAt, "expiresAt cannot be null");
        }
    }

    /**
     * Stores or replaces the active recovery token for a user.
     *
     * <p><b>Use Cases:</b> {@code requestPasswordReset}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId} and non-null {@code token}.</li>
     *   <li><b>Success:</b> stores {@code token} keyed by {@code userId}, replacing any previously active token.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @param token  non-null recovery token record
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws NullPointerException     if {@code token} is null
     * @throws DataAccessException      if the storage write fails
     */
    void saveResetToken(String userId, ResetToken token);

    /**
     * Retrieves the active recovery token for a user, if any.
     *
     * <p><b>Use Cases:</b> {@code resetPassword}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the active {@link ResetToken}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no active token exists.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @return active recovery token if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<ResetToken> findResetToken(String userId);

    /**
     * Removes any active recovery token for a user (idempotent).
     *
     * <p><b>Use Cases:</b> {@code resetPassword}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> removes the stored recovery token if present; subsequent lookups return empty.</li>
     *   <li><b>Empty result:</b> no-op when no active token exists (idempotent).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if deleting fails.</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage write fails
     */
    void removeResetToken(String userId);
}
