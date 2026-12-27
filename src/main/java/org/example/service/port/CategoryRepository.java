package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.vo.Category;

/**
 * Outbound persistence port for managing {@link Category} value objects.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface CategoryRepository {

    /**
     * Retrieves a category by its unique identifier.
     *
     * <p><b>Use Cases:</b> category validation, product creation/edit, and visibility checks.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code categoryId}.</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link Category}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no category has {@code categoryId}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param categoryId non-blank category identifier
     * @return matching category if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code categoryId} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<Category> findById(String categoryId);

    /**
     * Returns a snapshot list of all active categories ({@code category.active() == true}).
     *
     * <p><b>Use Cases:</b> browse categories, list active products, search products, and filter catalog.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> none.</li>
     *   <li><b>Success:</b> returns an unmodifiable list of active categories without ordering guarantees.</li>
     *   <li><b>Empty result:</b> returns an empty unmodifiable list when lookup completes and no active category exists.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to an empty list).</li>
     * </ul>
     *
     * @return unmodifiable list of active categories
     * @throws DataAccessException if the storage read fails
     */
    List<Category> findAllActive();

    /**
     * Persists a category, overwriting any existing category with the same {@code category.id()}.
     *
     * <p><b>Use Cases:</b> initial seed setup ({@code ApplicationDataSeeder}) and admin catalog setup.
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code category}.</li>
     *   <li><b>Success:</b> stores {@code category}; subsequent lookups reflect the saved state.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param category non-null category value object
     * @throws NullPointerException if {@code category} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(Category category);
}
