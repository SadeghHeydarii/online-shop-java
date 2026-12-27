package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.vo.CartItem;

/**
 * Outbound port for tracking checkout cart-item snapshots associated with pending orders,
 * allowing selective post-payment cart cleanup without discarding concurrent cart edits.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface CheckoutSnapshotRepository {

    /**
     * Stores an immutable copy of checked-out cart items for an order, overwriting any
     * existing snapshot keyed by {@code orderId}.
     *
     * <p><b>Use Cases:</b> {@code checkout} ({@code OrderCheckoutService}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code orderId} and non-null {@code items}.</li>
     *   <li><b>Success:</b> stores an immutable copy of {@code items} keyed by trimmed {@code orderId}, visible to a subsequent {@link #removeSnapshot(String)}.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param orderId non-blank order identifier
     * @param items   non-null list of checked-out cart items
     * @throws IllegalArgumentException if {@code orderId} is null or blank
     * @throws NullPointerException     if {@code items} is null
     * @throws DataAccessException      if the storage write fails
     */
    void saveSnapshot(String orderId, List<CartItem> items);

    /**
     * Atomically removes and returns the checkout snapshot for an order, if present.
     *
     * <p><b>Use Cases:</b> {@code processPayment} ({@code OrderPaymentService}) and
     * {@code cancelOrder} ({@code OrderFulfillmentService}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code orderId}.</li>
     *   <li><b>Success:</b> removes the stored snapshot and returns it once wrapped in an {@link Optional}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no snapshot exists for {@code orderId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading or removing fails (never mapped to empty).</li>
     * </ul>
     *
     * @param orderId non-blank order identifier
     * @return snapshot item list if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code orderId} is null or blank
     * @throws DataAccessException      if the storage read/delete fails
     */
    Optional<List<CartItem>> removeSnapshot(String orderId);
}
