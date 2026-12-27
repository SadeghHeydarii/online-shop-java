package org.example.service.port;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.example.exception.DataAccessException;
import org.example.model.entity.Product;
import org.example.model.vo.Money;

/**
 * Outbound persistence port for managing {@link Product} catalog entities.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface ProductRepository {

    /**
     * Retrieves a product by its unique identifier.
     *
     * <p><b>Use Cases:</b> product details, cart availability checks, checkout, inventory/catalog admin,
     * and verified review submission.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code productId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link Product}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no product has {@code productId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param productId non-blank product identifier
     * @return matching product if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code productId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<Product> findById(String productId);

    /**
     * Returns a snapshot list of all stored products (active and inactive).
     *
     * <p><b>Use Cases:</b> admin view all products ({@code CatalogManagementService.getAllProducts}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> none.</li>
     *   <li><b>Success:</b> returns an unmodifiable snapshot list of all products.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no products exist.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @return unmodifiable list of all products
     * @throws DataAccessException if the storage read fails
     */
    List<Product> findAll();

    /**
     * Retrieves all active products whose category identifier is contained in {@code activeCategoryIds}.
     *
     * <p><b>Use Cases:</b> storefront browse active products and browse products by category
     * ({@code CatalogQueryService}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code activeCategoryIds} set (if empty, returns {@code List.of()}).</li>
     *   <li><b>Success:</b> returns an unmodifiable list of matching active products without ordering guarantees.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no product matches.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param activeCategoryIds non-null set of active category IDs
     * @return unmodifiable list of visible active products
     * @throws NullPointerException if {@code activeCategoryIds} is null
     * @throws DataAccessException  if the storage read fails
     */
    List<Product> findActiveByCategoryIds(Set<String> activeCategoryIds);

    /**
     * Searches active products within {@code activeCategoryIds} whose name or description contains
     * {@code keyword.trim().toLowerCase(Locale.ROOT)} (case-insensitive). A blank keyword matches
     * all active products in {@code activeCategoryIds}.
     *
     * <p><b>Use Cases:</b> guest/customer catalog search ({@code CatalogQueryService.searchProducts}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code keyword} and non-null {@code activeCategoryIds}.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of matching active products without ordering guarantees.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no product matches.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param keyword           non-null search text (trimmed and matched case-insensitively)
     * @param activeCategoryIds non-null set of active category IDs
     * @return unmodifiable list of matching active products
     * @throws NullPointerException if {@code keyword} or {@code activeCategoryIds} is null
     * @throws DataAccessException  if the storage read fails
     */
    List<Product> searchActive(String keyword, Set<String> activeCategoryIds);

    /**
     * Filters active products within {@code activeCategoryIds} by optional category and inclusive
     * price bounds without applying sorting (sorting remains in {@code CatalogQueryService}).
     *
     * <p><b>Use Cases:</b> guest/customer filter and sort catalog ({@code CatalogQueryService.filterAndSort}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code activeCategoryIds}; optional {@code categoryId} (if non-blank, trimmed exact match);
     *       optional inclusive {@code minPrice} and {@code maxPrice} where {@code maxPrice >= minPrice} when both are provided.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of matching active products without ordering guarantees.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no product matches.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @param activeCategoryIds non-null set of active category IDs
     * @param categoryId        optional category identifier (null or blank disables category filtering)
     * @param minPrice          optional inclusive minimum price
     * @param maxPrice          optional inclusive maximum price
     * @return unmodifiable list of matching active products
     * @throws NullPointerException     if {@code activeCategoryIds} is null
     * @throws IllegalArgumentException if both {@code minPrice} and {@code maxPrice} are non-null and {@code maxPrice < minPrice}
     * @throws DataAccessException      if the storage read fails
     */
    List<Product> findActiveFiltered(Set<String> activeCategoryIds, String categoryId, Money minPrice, Money maxPrice);

    /**
     * Persists a new or updated {@link Product} entity, overwriting any existing record
     * with the same {@code product.getId()}.
     *
     * <p><b>Use Cases:</b> admin catalog management, stock adjustments, checkout/cancellation stock updates,
     * and review rating persistence.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code product}.</li>
     *   <li><b>Success:</b> saves {@code product}; subsequent queries reflect the saved state.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param product non-null product entity
     * @throws NullPointerException if {@code product} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(Product product);
}
