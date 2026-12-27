package org.example.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.example.exception.InvalidInputException;
import org.example.exception.ProductNotFoundException;
import org.example.exception.UnauthorizedActionException;
import org.example.model.entity.Product;
import org.example.model.vo.Review;
import org.example.service.api.PurchaseHistoryQuery;
import org.example.service.api.ReviewUseCase;
import org.example.service.port.IdGenerator;
import org.example.service.port.ProductRepository;
import org.example.service.port.ReviewRepository;

/**
 * Application service managing product ratings and verified-purchase customer reviews
 * via segregated review, product, purchase-history, ID, and time ports (SRP, ISP, DIP).
 *
 * <p>Note: in the in-memory repository setup there is no multi-repository transaction manager,
 * so appending the review and saving the updated product rating stats are performed sequentially.
 */
public class ReviewService implements ReviewUseCase {

    public static final int MAX_REVIEW_LENGTH = 2000;

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final PurchaseHistoryQuery purchaseHistoryQuery;
    private final IdGenerator idGenerator;
    private final Clock clock;

    /**
     * Constructs a {@code ReviewService} with all required segregated ports and clock.
     *
     * @param reviewRepository     persistence port for review value objects
     * @param productRepository    persistence port for verifying product existence and persisting rating stats
     * @param purchaseHistoryQuery narrow read-only query checking verified customer purchases
     * @param idGenerator          identifier generator for review IDs
     * @param clock                clock for deterministic review timestamps
     */
    public ReviewService(ReviewRepository reviewRepository,
                         ProductRepository productRepository,
                         PurchaseHistoryQuery purchaseHistoryQuery,
                         IdGenerator idGenerator,
                         Clock clock) {
        this.reviewRepository = Objects.requireNonNull(reviewRepository, "reviewRepository cannot be null");
        this.productRepository = Objects.requireNonNull(productRepository, "productRepository cannot be null");
        this.purchaseHistoryQuery = Objects.requireNonNull(purchaseHistoryQuery, "purchaseHistoryQuery cannot be null");
        this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public void addReview(String userId, String authorName, String productId, int rating, String comment) {
        String targetUserId = requireNonBlank(userId, "User ID");
        String targetAuthor = requireNonBlank(authorName, "Author name");
        String targetProductId = requireNonBlank(productId, "Product ID");
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Rating must be between 1 and 5 inclusive, got: " + rating);
        }
        if (comment == null || comment.isBlank() || comment.length() > MAX_REVIEW_LENGTH) {
            throw new InvalidInputException("Review text must contain 1 to " + MAX_REVIEW_LENGTH + " characters");
        }

        Product product = productRepository.findById(targetProductId)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID '" + targetProductId + "' was not found"));

        if (!purchaseHistoryQuery.hasPurchasedProduct(targetUserId, targetProductId)) {
            throw new UnauthorizedActionException(
                    "User '" + targetUserId + "' cannot review product '" + targetProductId
                            + "' because they have not purchased it in a completed or paid order"
            );
        }

        Review review = new Review(
                idGenerator.nextId("rev"),
                targetUserId,
                targetAuthor,
                targetProductId,
                rating,
                comment.trim(),
                LocalDateTime.now(clock)
        );

        reviewRepository.addReview(review);
        product.updateRatingStats(rating);
        productRepository.save(product);
    }

    @Override
    public List<Review> getProductReviews(String productId) {
        String targetProductId = requireNonBlank(productId, "Product ID");
        return reviewRepository.findByProductId(targetProductId);
    }

    private static String requireNonBlank(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldLabel + " cannot be null or blank");
        }
        return value.trim();
    }
}
