package org.example.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.exception.CategoryNotFoundException;
import org.example.exception.DataAccessException;
import org.example.exception.InsufficientStockException;
import org.example.exception.InvalidInputException;
import org.example.exception.ProductNotFoundException;
import org.example.infrastructure.catalog.DefaultNameSort;
import org.example.infrastructure.catalog.MapProductSortRegistry;
import org.example.infrastructure.catalog.PriceAscendingSort;
import org.example.infrastructure.catalog.RatingSort;
import org.example.infrastructure.persistence.InMemoryCategoryRepository;
import org.example.infrastructure.persistence.InMemoryProductRepository;
import org.example.model.entity.Product;
import org.example.model.vo.Category;
import org.example.model.vo.Money;
import org.example.model.vo.Quantity;
import org.example.service.port.CategoryRepository;
import org.example.service.port.ProductRepository;
import org.example.service.port.ProductSortStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CatalogQueryServiceTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private CatalogQueryService queryService;
    private Product laptop;
    private Product book;
    private Product hidden;

    @BeforeEach
    void setUp() {
        productRepository = new InMemoryProductRepository();
        categoryRepository = new InMemoryCategoryRepository();
        categoryRepository.save(new Category("CAT-TECH", "Technology", "Gear", true));
        categoryRepository.save(new Category("CAT-BOOK", "Books", "Reading", true));
        categoryRepository.save(new Category("CAT-OLD", "Archive", "Inactive", false));

        laptop = new Product("p-laptop", "ThinkPad", "Developer laptop",
                new Money(new BigDecimal("900000.00"), "IRR"), 5, "CAT-TECH",
                LocalDateTime.of(2026, 11, 20, 10, 0));
        laptop.updateRatingStats(4);

        book = new Product("p-book", "Clean Code", "Craftsmanship handbook",
                new Money(new BigDecimal("150000.00"), "IRR"), 12, "CAT-BOOK",
                LocalDateTime.of(2026, 11, 22, 10, 0));
        book.updateRatingStats(5);

        hidden = new Product("p-old", "Legacy Item", "Inactive category item",
                new Money(new BigDecimal("50000.00"), "IRR"), 10, "CAT-OLD",
                LocalDateTime.of(2026, 11, 15, 10, 0));

        productRepository.save(laptop);
        productRepository.save(book);
        productRepository.save(hidden);

        queryService = new CatalogQueryService(
                productRepository,
                categoryRepository,
                new MapProductSortRegistry(new DefaultNameSort(), new PriceAscendingSort(), new RatingSort())
        );
    }

    @Test
    void queriesExcludeInactiveProductsAndFilterCorrectly() {
        assertEquals(List.of(book, laptop), queryService.getAllActiveProducts());
        assertEquals(List.of(book), queryService.searchProducts("craftsmanship"));
        assertEquals(List.of(laptop), queryService.getProductsByCategory("CAT-TECH"));
        assertEquals(2, queryService.getActiveCategories().size());
        assertThrows(CategoryNotFoundException.class, () -> queryService.getProductsByCategory("CAT-OLD"));
    }

    @Test
    void validatesAvailabilityAndMissingProducts() {
        assertSame(laptop, queryService.requireAvailableProduct("p-laptop", new Quantity(3)));
        assertThrows(InsufficientStockException.class,
                () -> queryService.requireAvailableProduct("p-laptop", new Quantity(99)));
        assertThrows(InvalidInputException.class,
                () -> queryService.requireAvailableProduct("p-old", new Quantity(1)));
        assertThrows(ProductNotFoundException.class, () -> queryService.getProductById("missing"));
    }

    @Test
    void acceptsCustomSortStrategyWithoutModifyingQueryService_OcpVerification() {
        ProductSortStrategy stockDescSort = new ProductSortStrategy() {
            @Override
            public String key() {
                return "stock_desc";
            }

            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparingInt(Product::getAvailableStock).reversed();
            }
        };

        CatalogQueryService extensibleQuery = new CatalogQueryService(
                productRepository,
                categoryRepository,
                new MapProductSortRegistry(new DefaultNameSort(), stockDescSort)
        );

        assertEquals(List.of("price_asc", "rating"), queryService.getAvailableSortOptions());
        assertEquals(List.of(book, laptop), extensibleQuery.filterAndSort(null, null, null, "stock_desc"));
        assertEquals(List.of("stock_desc"), extensibleQuery.getAvailableSortOptions());
        assertThrows(InvalidInputException.class,
                () -> extensibleQuery.filterAndSort(null, null, null, "nonexistent"));
    }

    @Test
    void catalogQueriesDelegateToRepositoryWithoutCallingFindAll() {
        AtomicInteger findAllCalls = new AtomicInteger(0);

        ProductRepository countingRepo = new ProductRepository() {
            @Override
            public Optional<Product> findById(String productId) {
                return productRepository.findById(productId);
            }

            @Override
            public List<Product> findAll() {
                findAllCalls.incrementAndGet();
                return productRepository.findAll();
            }

            @Override
            public List<Product> findActiveByCategoryIds(Set<String> activeCategoryIds) {
                return productRepository.findActiveByCategoryIds(activeCategoryIds);
            }

            @Override
            public List<Product> searchActive(String keyword, Set<String> activeCategoryIds) {
                return productRepository.searchActive(keyword, activeCategoryIds);
            }

            @Override
            public List<Product> findActiveFiltered(Set<String> activeCategoryIds, String categoryId, Money minPrice, Money maxPrice) {
                return productRepository.findActiveFiltered(activeCategoryIds, categoryId, minPrice, maxPrice);
            }

            @Override
            public void save(Product product) {
                productRepository.save(product);
            }
        };

        CatalogQueryService spyQuery = new CatalogQueryService(
                countingRepo,
                categoryRepository,
                new MapProductSortRegistry(new DefaultNameSort(), new PriceAscendingSort(), new RatingSort())
        );

        assertEquals(2, spyQuery.getAllActiveProducts().size());
        assertEquals(1, spyQuery.searchProducts("clean").size());
        assertEquals(1, spyQuery.filterAndSort("CAT-TECH", null, null, "price_asc").size());
        assertEquals(2, spyQuery.getActiveCategories().size());
        assertEquals(1, spyQuery.getProductsByCategory("CAT-BOOK").size());
        assertEquals(0, findAllCalls.get());
    }

    @Test
    void propagatesDataAccessExceptionOnRepositoryFailure() {
        ProductRepository failingProductRepo = new ProductRepository() {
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
            public void save(Product product) {
                throw new DataAccessException("storage down");
            }
        };

        CatalogQueryService failingQuery = new CatalogQueryService(
                failingProductRepo,
                categoryRepository,
                new MapProductSortRegistry(new DefaultNameSort())
        );

        assertThrows(DataAccessException.class, failingQuery::getAllActiveProducts);
        assertThrows(DataAccessException.class, () -> failingQuery.searchProducts("clean"));
        assertThrows(DataAccessException.class, () -> failingQuery.getProductById("p-laptop"));
    }
}
