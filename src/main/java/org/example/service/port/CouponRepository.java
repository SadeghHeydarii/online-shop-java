package org.example.service.port;

import java.util.Optional;
import org.example.exception.DataAccessException;
import org.example.model.vo.Coupon;

/**
 * Outbound persistence port for promotional {@link Coupon} value objects.
 *
 * <p>Every method documents its four-part contract: input requirements, successful result /
 * post-condition, empty-result semantics, and data-access failure behavior via
 * {@link DataAccessException}.
 */
public interface CouponRepository {

    /**
     * Finds a coupon by its code after trimming and upper-casing with {@code Locale.ROOT}.
     *
     * <p><b>Use Cases:</b> checkout pricing / coupon validation ({@code CouponDiscountPolicy}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null, non-blank {@code code} (trimmed and normalized case-insensitively).</li>
     *   <li><b>Success:</b> returns an {@link Optional} containing the matching {@link Coupon}.</li>
     *   <li><b>Empty result:</b> returns {@link Optional#empty()} when lookup completes and no coupon matches {@code code}.</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if reading fails (never mapped to empty).</li>
     * </ul>
     *
     * @param code non-blank coupon code
     * @return matching coupon if present, otherwise {@link Optional#empty()}
     * @throws IllegalArgumentException if {@code code} is null or blank
     * @throws DataAccessException      if the storage read fails
     */
    Optional<Coupon> findByCode(String code);

    /**
     * Persists a promotional coupon keyed by its normalized code ({@code trim().toUpperCase(Locale.ROOT)}),
     * overwriting any existing coupon with the same normalized code.
     *
     * <p><b>Use Cases:</b> initial seed setup ({@code ApplicationDataSeeder}).
     *
     * <p><b>Contract:</b>
     * <ul>
     *   <li><b>Input:</b> non-null {@code coupon}.</li>
     *   <li><b>Success:</b> stores {@code coupon}; subsequent {@link #findByCode(String)} calls return the saved state.</li>
     *   <li><b>Empty result:</b> not applicable (write operation).</li>
     *   <li><b>Data-access error:</b> throws {@link DataAccessException} if persisting fails.</li>
     * </ul>
     *
     * @param coupon non-null coupon value object
     * @throws NullPointerException if {@code coupon} is null
     * @throws DataAccessException  if the storage write fails
     */
    void save(Coupon coupon);
}
