package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;

/**
 * Outbound persistence port for managing {@link Order} aggregate roots.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface OrderRepository {

    /**
     * Retrieves an order by its unique identifier.
     *
     * <p><b>Use Cases:</b> order details, payment, fulfillment, cancellation, and verified review check.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code orderId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link Order}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no order has {@code orderId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param orderId non-blank order identifier
     * @return matching order if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code orderId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<Order> findById(String orderId);

    /**
     * Retrieves all orders placed by the specified user without ordering guarantees.
     *
     * <p><b>Use Cases:</b> customer order history ({@code OrderFulfillmentService.getOrderHistory})
     * and verified purchase check ({@code ReviewService.addReview}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code userId}.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of the user's orders.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and the user has no orders.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param userId non-blank user identifier
     * @return unmodifiable list of the user's orders
     * @throws IllegalArgumentException if {@code userId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    List<Order> findByUserId(String userId);

    /**
     * Retrieves all orders currently in the given status without ordering guarantees.
     *
     * <p><b>Use Cases:</b> admin filter orders by status ({@code OrderFulfillmentService.getOrdersByStatus}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code status}.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of orders matching {@code status}.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no order has {@code status}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param status non-null order status to match
     * @return unmodifiable list of matching orders
     * @throws NullPointerException if {@code status} is null
     * @throws DataAccessException  if the storage read fails
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Returns a snapshot list of all stored orders without ordering guarantees.
     *
     * <p><b>Use Cases:</b> admin view all orders ({@code OrderFulfillmentService.getAllOrders}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> none.</li>
     *   <li><b>Success:</b> returns an unmodifiable snapshot list of all orders.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no orders exist.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @return unmodifiable list of all orders
     * @throws DataAccessException if the storage read fails
     */
    List<Order> findAll();

    /**
     * Persists a new or updated {@link Order} aggregate, overwriting any existing record
     * with the same {@code order.getOrderId()}.
     *
     * <p><b>Use Cases:</b> checkout, payment processing, status progression, and cancellation.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code order}.</li>
     *   <li><b>Success:</b> saves {@code order}; subsequent queries reflect the saved state.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param order non-null order entity
     * @throws NullPointerException if {@code order} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(Order order);
}
