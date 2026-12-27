package org.example.cli.menu;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import org.example.cli.ConsoleIO;
import org.example.cli.view.ProductTablePrinter;
import org.example.exception.DataAccessException;
import org.example.infrastructure.catalog.DefaultNameSort;
import org.example.infrastructure.catalog.MapProductSortRegistry;
import org.example.infrastructure.persistence.InMemoryCategoryRepository;
import org.example.infrastructure.persistence.InMemoryProductRepository;
import org.example.infrastructure.security.UuidIdGenerator;
import org.example.model.entity.Product;
import org.example.model.vo.Category;
import org.example.model.vo.Money;
import org.example.service.CatalogManagementService;
import org.example.service.CatalogQueryService;
import org.example.service.api.CatalogQueryUseCase;
import org.example.service.port.ProductSortStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CatalogMenu Dynamic Sort & OCP Tests")
class CatalogMenuTest {

    @Test
    @DisplayName("handleFilterAndSort discovers newly registered sort strategies dynamically without modifying CatalogMenu")
    void rendersCustomSortStrategyDynamically() {
        var productRepo = new InMemoryProductRepository();
        var categoryRepo = new InMemoryCategoryRepository();
        categoryRepo.save(new Category("CAT-TECH", "Technology", "Hardware"));

        Clock clock = Clock.systemDefaultZone();
        var catalogAdmin = new CatalogManagementService(productRepo, categoryRepo, new UuidIdGenerator(), clock);
        catalogAdmin.addProduct("Item A", "Low stock item", new Money(new BigDecimal("1000.00"), "IRR"), 2, "CAT-TECH");
        catalogAdmin.addProduct("Item B", "High stock item", new Money(new BigDecimal("2000.00"), "IRR"), 50, "CAT-TECH");

        ProductSortStrategy stockDesc = new ProductSortStrategy() {
            @Override
            public String key() {
                return "stock_desc";
            }

            @Override
            public Comparator<Product> comparator() {
                return Comparator.comparingInt(Product::getAvailableStock).reversed();
            }
        };

        var catalogQuery = new CatalogQueryService(
                productRepo, categoryRepo, new MapProductSortRegistry(new DefaultNameSort(), stockDesc));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleIO io = new ConsoleIO(
                new ByteArrayInputStream("\n\n\n2\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8)
        );

        CatalogMenu menu = new CatalogMenu(catalogQuery, null, new ProductTablePrinter(io), io);
        menu.handleFilterAndSort();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("2. stock_desc"));
        assertTrue(output.indexOf("Item B") < output.indexOf("Item A"));
    }

    @Test
    @DisplayName("handleFilterAndSort re-prompts invalid price filters instead of ignoring them silently")
    void rePromptsInvalidOptionalPriceFilter() {
        var productRepo = new InMemoryProductRepository();
        var categoryRepo = new InMemoryCategoryRepository();
        categoryRepo.save(new Category("CAT-TECH", "Technology", "Hardware"));

        Clock clock = Clock.systemDefaultZone();
        var catalogAdmin = new CatalogManagementService(productRepo, categoryRepo, new UuidIdGenerator(), clock);
        catalogAdmin.addProduct("Cheap Cable", "USB cable", new Money(new BigDecimal("500.00"), "IRR"), 10, "CAT-TECH");
        catalogAdmin.addProduct("Premium Mouse", "Wireless mouse", new Money(new BigDecimal("1500.00"), "IRR"), 5, "CAT-TECH");

        var catalogQuery = new CatalogQueryService(
                productRepo, categoryRepo, new MapProductSortRegistry(new DefaultNameSort()));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // category=blank, minPrice="abc" (invalid) -> "1000" (valid), maxPrice=blank, sort=1
        ConsoleIO io = new ConsoleIO(
                new ByteArrayInputStream("\nabc\n1000\n\n1\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8)
        );

        CatalogMenu menu = new CatalogMenu(catalogQuery, null, new ProductTablePrinter(io), io);
        menu.handleFilterAndSort();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("[WARNING] Invalid minimum price format. Please enter a valid number or leave blank."));
        assertTrue(output.contains("Premium Mouse"));
        assertFalse(output.contains("Cheap Cable"));
    }

    @Test
    @DisplayName("CatalogMenu displays distinct storage error message when catalog queries throw DataAccessException")
    void displaysDistinctStorageErrorOnDataAccessException() {
        CatalogQueryUseCase failingQuery = new CatalogQueryUseCase() {
            @Override
            public List<Product> getAllActiveProducts() {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public Product getProductById(String productId) {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public List<Product> searchProducts(String query) {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public List<Product> filterAndSort(String categoryId, Money minPrice, Money maxPrice, String sortBy) {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public List<Category> getActiveCategories() {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public List<Product> getProductsByCategory(String categoryId) {
                throw new DataAccessException("Catalog DB offline");
            }

            @Override
            public List<String> getAvailableSortOptions() {
                return List.of();
            }
        };

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ConsoleIO io = new ConsoleIO(
                new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8)
        );

        CatalogMenu menu = new CatalogMenu(failingQuery, null, new ProductTablePrinter(io), io);
        menu.handleBrowseProducts();
        menu.handleBrowseCategories();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Storage error while accessing catalog data: Catalog DB offline"));
        assertFalse(output.contains("No active categories available"));
    }
}
