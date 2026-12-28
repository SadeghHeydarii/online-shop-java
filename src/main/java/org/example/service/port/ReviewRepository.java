package org.example.service.port;

import java.util.List;
import org.example.exception.DataAccessException;
import org.example.model.vo.Review;

/**
 * Outbound persistence port for storing and querying product {@link Review} value objects.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface ReviewRepository {

    /**
     * Appends a customer review for its target product while preserving insertion order.
     *
     * <p><b>Use Cases:</b> customer submits a verified product review ({@code ReviewService.addReview}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code review}.</li>
     *   <li><b>Success:</b> appends {@code review} to the product's review history; subsequent {@link #findByProductId(String)} calls include it in order.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param review non-null review value object
     * @throws NullPointerException if {@code review} is null
     * @throws DataAccessException  if the storage write fails
     */
    void addReview(Review review);

    /**
     * Retrieves all recorded reviews for the given product in insertion order.
     *
     * <p><b>Use Cases:</b> display product reviews on product details view ({@code ReviewService.getProductReviews}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code productId}.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of recorded reviews for the product.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no reviews exist for {@code productId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param productId non-blank product identifier
     * @return unmodifiable list of reviews (empty if none exist)
     * @throws IllegalArgumentException if {@code productId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    List<Review> findByProductId(String productId);
}
