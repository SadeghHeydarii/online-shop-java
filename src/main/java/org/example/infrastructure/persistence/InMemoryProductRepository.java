package org.example.infrastructure.persistence;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.example.model.entity.Product;
import org.example.model.vo.Money;
import org.example.service.port.ProductRepository;

/**
 * Thread-safe in-memory implementation of {@link ProductRepository}.
 */
public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> store;

    /**
     * Constructs an empty {@code InMemoryProductRepository}.
     */
    public InMemoryProductRepository() {
        this(new ConcurrentHashMap<>());
    }

    /**
     * Constructs an {@code InMemoryProductRepository} backed by the provided map.
     *
     * @param store non-null backing map keyed by product ID
     */
    public InMemoryProductRepository(Map<String, Product> store) {
        this.store = Objects.requireNonNull(store, "store cannot be null");
    }

    @Override
    public Optional<Product> findById(String productId) {
        String id = RepositoryPreconditions.requireNonBlank(productId, "productId");
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public List<Product> findActiveByCategoryIds(Set<String> activeCategoryIds) {
        Objects.requireNonNull(activeCategoryIds, "activeCategoryIds cannot be null");
        if (activeCategoryIds.isEmpty()) {
            return List.of();
        }
        return store.values().stream()
                .filter(product -> product.isActive() && activeCategoryIds.contains(product.getCategoryId()))
                .toList();
    }

    @Override
    public List<Product> searchActive(String keyword, Set<String> activeCategoryIds) {
        Objects.requireNonNull(keyword, "keyword cannot be null");
        Objects.requireNonNull(activeCategoryIds, "activeCategoryIds cannot be null");
        if (activeCategoryIds.isEmpty()) {
            return List.of();
        }
        String term = keyword.trim().toLowerCase(Locale.ROOT);
        return store.values().stream()
                .filter(product -> product.isActive() && activeCategoryIds.contains(product.getCategoryId()))
                .filter(product -> product.getName().toLowerCase(Locale.ROOT).contains(term)
                        || product.getDescription().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    @Override
    public List<Product> findActiveFiltered(Set<String> activeCategoryIds, String categoryId, Money minPrice, Money maxPrice) {
        Objects.requireNonNull(activeCategoryIds, "activeCategoryIds cannot be null");
        if (minPrice != null && maxPrice != null && maxPrice.isLessThan(minPrice)) {
            throw new IllegalArgumentException("minPrice cannot exceed maxPrice");
        }
        if (activeCategoryIds.isEmpty()) {
            return List.of();
        }
        String normalizedCategoryId = (categoryId != null && !categoryId.isBlank()) ? categoryId.trim() : null;
        return store.values().stream()
                .filter(product -> product.isActive() && activeCategoryIds.contains(product.getCategoryId()))
                .filter(product -> normalizedCategoryId == null || product.getCategoryId().equals(normalizedCategoryId))
                .filter(product -> minPrice == null || !product.getPrice().isLessThan(minPrice))
                .filter(product -> maxPrice == null || !maxPrice.isLessThan(product.getPrice()))
                .toList();
    }

    @Override
    public void save(Product product) {
        Objects.requireNonNull(product, "product cannot be null");
        store.put(product.getId(), product);
    }
}
