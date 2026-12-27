package org.example.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.exception.DataAccessException;
import org.example.exception.InvalidInputException;
import org.example.exception.ProductNotFoundException;
import org.example.exception.UnauthorizedActionException;
import org.example.infrastructure.persistence.InMemoryReviewRepository;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.vo.Money;
import org.example.model.vo.Review;
import org.example.service.api.PurchaseHistoryQuery;
import org.example.service.port.ProductRepository;
import org.example.service.port.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReviewServicePortTest {

    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-11-25T10:15:00Z"), ZoneOffset.UTC);
    private ReviewRepository reviewRepository;
    private Product product;
    private AtomicInteger productSaveCount;
    private ReviewService reviewService;
    private PurchaseHistoryQuery purchaseHistory;

    @BeforeEach
    void setUp() {
        reviewRepository = new InMemoryReviewRepository();
        product = new Product("prod-1", "Clean Code", "Book",
                new Money(new BigDecimal("150000.00"), "IRR"), 20, "CAT-BOOK");
        productSaveCount = new AtomicInteger(0);
        AtomicInteger seq = new AtomicInteger(1);

        ProductRepository productRepository = new ProductRepository() {
            @Override
            public Optional<Product> findById(String productId) {
                return "prod-1".equals(productId) ? Optional.of(product) : Optional.empty();
            }

            @Override
            public List<Product> findAll() {
                return List.of(product);
            }

            @Override
            public List<Product> findActiveByCategoryIds(Set<String> activeCategoryIds) {
                return List.of();
            }

            @Override
            public List<Product> searchActive(String keyword, Set<String> activeCategoryIds) {
                return List.of();
            }

            @Override
            public List<Product> findActiveFiltered(Set<String> activeCategoryIds, String categoryId, Money minPrice, Money maxPrice) {
                return List.of();
            }

            @Override
            public void save(Product saved) {
                productSaveCount.incrementAndGet();
                product = saved;
            }
        };

        purchaseHistory = new PurchaseHistoryQuery() {
            @Override
            public List<Order> getOrderHistory(String userId) {
                return List.of();
            }

            @Override
            public boolean hasPurchasedProduct(String userId, String productId) {
                return "verified-buyer".equals(userId) && "prod-1".equals(productId);
            }
        };

        reviewService = new ReviewService(
                reviewRepository,
                productRepository,
                purchaseHistory,
                prefix -> prefix + "-" + seq.getAndIncrement(),
                fixedClock
        );
    }

    @Test
    void recordsReviewPersistsUpdatedProductStatsAndUsesClockTimestamp() {
        reviewService.addReview("verified-buyer", "Sara", "prod-1", 5, "Excellent book!");

        List<Review> stored = reviewService.getProductReviews("prod-1");
        assertEquals(1, stored.size());
        assertEquals("rev-1", stored.getFirst().reviewId());
        assertEquals(LocalDateTime.of(2026, 11, 25, 10, 15), stored.getFirst().createdAt());
        assertEquals(1, productSaveCount.get());
        assertEquals(5.0, product.getAverageRating(), 1e-6);
        assertEquals(1, product.getReviewCount());
    }

    @Test
    void enforcesVerifiedPurchaseAndValidInputsViaPorts() {
        assertThrows(UnauthorizedActionException.class,
                () -> reviewService.addReview("stranger", "Bob", "prod-1", 4, "Nice"));
        assertThrows(ProductNotFoundException.class,
                () -> reviewService.addReview("verified-buyer", "Sara", "missing", 5, "Great"));
        assertThrows(InvalidInputException.class,
                () -> reviewService.addReview("verified-buyer", "Sara", "prod-1", 6, "Out of range"));
        assertEquals(0, productSaveCount.get());
    }

    @Test
    void propagatesDataAccessExceptionWithoutMappingToProductNotFound() {
        ProductRepository failingRepo = new ProductRepository() {
            @Override
            public Optional<Product> findById(String productId) {
                throw new DataAccessException("storage down");
            }

            @Override
            public List<Product> findAll() {
                throw new DataAccessException("storage down");
            }

            @Override
            public List<Product> findActiveByCategoryIds(Set<String> activeCategoryIds) {
                throw new DataAccessException("storage down");
            }

            @Override
            public List<Product> searchActive(String keyword, Set<String> activeCategoryIds) {
                throw new DataAccessException("storage down");
            }

            @Override
            public List<Product> findActiveFiltered(Set<String> activeCategoryIds, String categoryId, Money minPrice, Money maxPrice) {
                throw new DataAccessException("storage down");
            }

            @Override
            public void save(Product saved) {
                throw new DataAccessException("storage down");
            }
        };

        ReviewService serviceWithFailingRepo = new ReviewService(
                reviewRepository, failingRepo, purchaseHistory, prefix -> prefix + "-1", fixedClock);

        assertThrows(DataAccessException.class,
                () -> serviceWithFailingRepo.addReview("verified-buyer", "Sara", "prod-1", 5, "Great"));
    }
}
