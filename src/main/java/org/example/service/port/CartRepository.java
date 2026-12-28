package org.example.service.port;

import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.entity.Cart;

/**
 * Outbound persistence port for managing customer {@link Cart} aggregates.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface CartRepository {

    /**
     * Retrieves an existing shopping cart for the given user if present.
     *
     * @param userId non-blank user identifier
     * @return cart if found, otherwise empty
     * @throws IllegalArgumentException if {@code userId} is null or blank
     */
    Optional<Cart> findByUserId(String userId);

    /**
     * Retrieves the user's cart, or creates and stores a new empty cart if none exists.
     *
     * <p><b>Use Cases:</b> {@code getCart}, {@code addItem}, {@code updateItemQuantity},
     * {@code removeItem}, {@code clearCart}, {@code removeCheckedOutItems}, and {@code checkout}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> returns the existing {@link Cart} for {@code userId}, or creates, stores, and returns a new empty cart.</li>
     *   <li><b>Empty result:</b> never empty — absence causes a fresh empty cart to be persisted and returned.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading or creating fails.</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @return existing or newly created {@link Cart} owned by {@code userId}
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage read or write fails
     */
    Cart getOrCreate(String userId);

    /**
     * Persists a {@link Cart} aggregate keyed by {@code cart.getUserId()}, overwriting any prior cart.
     *
     * <p><b>Use Cases:</b> {@code addItem}, {@code updateItemQuantity}, {@code removeItem},
     * {@code clearCart}, and {@code removeCheckedOutItems}.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code cart}.</li>
     *   <li><b>Success:</b> saves {@code cart} keyed by {@code cart.getUserId()}, replacing any prior snapshot.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param cart non-null cart entity
     * @throws NullPointerException if {@code cart} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(Cart cart);
}
