package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.entity.User;

/**
 * Outbound persistence port for managing {@link User} entities.
 *
 * <p>Owned by the application policy layer in accordance with the Dependency Inversion Principle (DIP).
 * Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface UserRepository {

    /**
     * Finds a user by their unique identifier.
     *
     * <p><b>Use Cases:</b> {@code getAuthenticatedUser}, {@code getProfile}, {@code updateProfile},
     * and address-book operations.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link User}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no user has {@code userId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param userId non-null, non-blank user identifier
     * @return matching user if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<User> findById(String userId);

    /**
     * Finds a user by email address (case-insensitive) or mobile phone number.
     *
     * <p><b>Use Cases:</b> {@code login}, {@code requestPasswordReset}, and {@code resetPassword}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code identifier} (email or phone).</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link User}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no user matches {@code identifier}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param identifier non-null, non-blank email or phone identifier
     * @return matching user if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code identifier} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<User> findByIdentifier(String identifier);

    /**
     * Checks whether any account is registered with the given email (case-insensitive).
     *
     * <p><b>Use Cases:</b> {@code register}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> email string; {@code null} or blank values are treated as a no-op lookup.</li>
     *   <li><b>Success:</b> returns {@code true} if an account already uses the trimmed email (case-insensitive),
     *       otherwise {@code false}.</li>
     *   <li><b>Empty result:</b> returns {@code false} when lookup completes with no match or when {@code email} is null/blank.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to {@code false}).</li>
     * </ul>
     *
     * @param email email string ({@code null} or blank returns {@code false})
     * @return {@code true} if an account already uses the email, otherwise {@code false}
     * @throws DataAccessException if the storage read fails
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether any account is registered with the given phone number.
     *
     * <p><b>Use Cases:</b> {@code register}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> phone string; {@code null} or blank values are treated as a no-op lookup.</li>
     *   <li><b>Success:</b> returns {@code true} if an account already uses the trimmed phone number,
     *       otherwise {@code false}.</li>
     *   <li><b>Empty result:</b> returns {@code false} when lookup completes with no match or when {@code phone} is null/blank.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to {@code false}).</li>
     * </ul>
     *
     * @param phone phone string ({@code null} or blank returns {@code false})
     * @return {@code true} if an account already uses the phone number, otherwise {@code false}
     * @throws DataAccessException if the storage read fails
     */
    boolean existsByPhone(String phone);

    /**
     * Checks whether any account other than {@code excludedUserId} uses the given phone number.
     *
     * <p><b>Use Cases:</b> {@code updateProfile}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> phone string ({@code null} or blank is a no-op lookup) and optional {@code excludedUserId}.</li>
     *   <li><b>Success:</b> returns {@code true} if another user holds the trimmed phone number, otherwise {@code false}.</li>
     *   <li><b>Empty result:</b> returns {@code false} when lookup completes with no other match or when {@code phone} is null/blank.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to {@code false}).</li>
     * </ul>
     *
     * @param phone          phone string ({@code null} or blank returns {@code false})
     * @param excludedUserId user identifier to exclude from the check (nullable)
     * @return {@code true} if another user holds the phone number, otherwise {@code false}
     * @throws DataAccessException if the storage read fails
     */
    boolean existsByPhoneExcludingUser(String phone, String excludedUserId);

    /**
     * Persists a new or updated {@link User} entity, overwriting any existing record
     * with the same {@code user.getId()}.
     *
     * <p><b>Use Cases:</b> {@code register}, {@code updateProfile}, address-book mutations,
     * and {@code ApplicationDataSeeder}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code user}.</li>
     *   <li><b>Success:</b> stores {@code user} keyed by {@code user.getId()}, replacing any prior snapshot.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param user non-null user entity
     * @throws NullPointerException if {@code user} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(User user);

    /**
     * Returns a snapshot list of all stored users.
     *
     * @return unmodifiable list of users
     */
    List<User> findAll();
}
