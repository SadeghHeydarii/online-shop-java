package org.example.service.port;

import java.util.Optional;
import org.example.exception.DataAccessException;

/**
 * Outbound persistence port for storing and retrieving user password hashes.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface CredentialRepository {

    /**
     * Stores or overwrites the cryptographic password hash for a user.
     *
     * <p><b>Use Cases:</b> {@code register}, {@code resetPassword}, and {@code ApplicationDataSeeder}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId} and {@code passwordHash}.</li>
     *   <li><b>Success:</b> saves {@code passwordHash} keyed by {@code userId}, replacing any previous hash.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param userId       non-blank user identifier
     * @param passwordHash non-blank cryptographic hash
     * @throws IllegalArgumentException if either parameter is null or blank
     * @throws DataAccessException      if the storage write fails
     */
    void savePasswordHash(String userId, String passwordHash);

    /**
     * Retrieves the stored password hash for the specified user.
     *
     * <p><b>Use Cases:</b> {@code login}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the stored hash.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no hash is stored for {@code userId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @return stored password hash if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<String> findPasswordHashByUserId(String userId);
}
