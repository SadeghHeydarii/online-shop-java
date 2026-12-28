package org.example.service.port;

import java.util.Optional;
import org.example.exception.DataAccessException;

/**
 * Outbound persistence port for managing active authentication session tokens.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface SessionRepository {

    /**
     * Records or overwrites an active session mapping from token to user identifier.
     *
     * <p><b>Use Cases:</b> {@code login}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code sessionToken} and {@code userId}.</li>
     *   <li><b>Success:</b> saves the token-to-user mapping, overwriting any prior owner for {@code sessionToken}.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param sessionToken non-blank session token
     * @param userId       non-blank authenticated user identifier
     * @throws IllegalArgumentException if either parameter is null or blank
     * @throws DataAccessException      if the storage write fails
     */
    void saveSession(String sessionToken, String userId);

    /**
     * Resolves the user identifier associated with an active session token.
     *
     * <p><b>Use Cases:</b> {@code getAuthenticatedUser}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> candidate {@code sessionToken}; {@code null} or blank values are intentionally treated as inactive.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the associated {@code userId}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when {@code sessionToken} is null/blank or lookup completes with no active session.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param sessionToken candidate session token ({@code null} or blank returns empty)
     * @return associated user identifier if active, otherwise {@link Optional#empty()}
     * @throws DataAccessException if the storage read fails
     */
    Optional<String> findUserIdByToken(String sessionToken);

    /**
     * Terminates a single active session token if present (idempotent).
     *
     * <p><b>Use Cases:</b> {@code logout}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> {@code sessionToken}; {@code null} is safely ignored.</li>
     *   <li><b>Success:</b> removes the session mapping if it existed; subsequent lookups return empty.</li>
     *   <li><b>Empty result:</b> no-op when the token does not exist (idempotent).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if deleting fails.</li>
     * </ul>
     *
     * @param sessionToken session token to remove ({@code null} ignored safely)
     * @throws DataAccessException if the storage write fails
     */
    void removeSession(String sessionToken);

    /**
     * Terminates all active sessions belonging to the specified user (idempotent).
     *
     * <p><b>Use Cases:</b> {@code resetPassword}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> removes every active session token mapped to {@code userId}.</li>
     *   <li><b>Empty result:</b> no-op when the user has no active sessions (idempotent).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if deleting fails.</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage write fails
     */
    void removeAllSessionsForUser(String userId);
}
