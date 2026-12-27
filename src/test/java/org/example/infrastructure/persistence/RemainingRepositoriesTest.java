package org.example.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.example.model.entity.Product;
import org.example.model.vo.CartItem;
import org.example.model.vo.Category;
import org.example.model.vo.Coupon;
import org.example.model.vo.Money;
import org.example.model.vo.Quantity;
import org.example.model.vo.Review;
import org.example.service.port.PasswordResetRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RemainingRepositoriesTest {

    @Test
    void productAndCategoryRepositoriesSaveAndQueryCleanly() {
        InMemoryCategoryRepository catRepo = new InMemoryCategoryRepository();
        Category activeCat = new Category("CAT-1", "Books", "Academic books", true);
        Category inactiveCat = new Category("CAT-2", "Archived", "Old items", false);
        catRepo.save(activeCat);
        catRepo.save(inactiveCat);
        assertEquals(activeCat, catRepo.findById("CAT-1").orElseThrow());
        assertEquals(List.of(activeCat), catRepo.findAllActive());
        assertThrows(UnsupportedOperationException.class, () -> catRepo.findAllActive().add(inactiveCat));

        InMemoryProductRepository prodRepo = new InMemoryProductRepository();
        Product product = new Product("prod-1", "Clean Code", "Book", new Money(BigDecimal.TEN, "IRR"), 5, "CAT-1");
        prodRepo.save(product);
        assertEquals(product, prodRepo.findById("prod-1").orElseThrow());
        assertEquals(1, prodRepo.findAll().size());
    }

    @Test
    void productRepositoryActiveSearchAndFilterQueriesHonorContracts() {
        InMemoryProductRepository prodRepo = new InMemoryProductRepository();
        Product activeBook = new Product("p1", "Clean Code", "Software book", new Money(new BigDecimal("100.00"), "IRR"), 5, "CAT-1");
        Product activePhone = new Product("p2", "Smart Phone", "Android device", new Money(new BigDecimal("500.00"), "IRR"), 3, "CAT-2");
        Product inactiveBook = new Product("p3", "Old Book", "Clean archive", new Money(new BigDecimal("50.00"), "IRR"), 2, "CAT-1");
        inactiveBook.setActive(false);
        Product hiddenCatProduct = new Product("p4", "Hidden Clean Item", "Secret", new Money(new BigDecimal("80.00"), "IRR"), 4, "CAT-INACTIVE");

        prodRepo.save(activeBook);
        prodRepo.save(activePhone);
        prodRepo.save(inactiveBook);
        prodRepo.save(hiddenCatProduct);

        Set<String> activeCats = Set.of("CAT-1", "CAT-2");

        List<Product> visible = prodRepo.findActiveByCategoryIds(activeCats);
        assertEquals(2, visible.size());
        assertTrue(visible.containsAll(List.of(activeBook, activePhone)));
        assertTrue(prodRepo.findActiveByCategoryIds(Set.of()).isEmpty());
        assertThrows(NullPointerException.class, () -> prodRepo.findActiveByCategoryIds(null));

        assertEquals(List.of(activeBook), prodRepo.searchActive("  CLEAN  ", activeCats));
        assertEquals(List.of(activePhone), prodRepo.searchActive("android", activeCats));
        assertEquals(2, prodRepo.searchActive("   ", activeCats).size());
        assertTrue(prodRepo.searchActive("nonexistent", activeCats).isEmpty());
        assertTrue(prodRepo.searchActive("clean", Set.of()).isEmpty());
        assertThrows(NullPointerException.class, () -> prodRepo.searchActive(null, activeCats));
        assertThrows(NullPointerException.class, () -> prodRepo.searchActive("clean", null));

        Money p100 = new Money(new BigDecimal("100.00"), "IRR");
        Money p200 = new Money(new BigDecimal("200.00"), "IRR");
        Money p500 = new Money(new BigDecimal("500.00"), "IRR");

        assertEquals(List.of(activeBook), prodRepo.findActiveFiltered(activeCats, " CAT-1 ", null, null));
        assertEquals(List.of(activeBook), prodRepo.findActiveFiltered(activeCats, null, p100, p200));
        assertEquals(List.of(activePhone), prodRepo.findActiveFiltered(activeCats, null, p500, p500));
        assertTrue(prodRepo.findActiveFiltered(activeCats, "CAT-1", p200, p500).isEmpty());
        assertTrue(prodRepo.findActiveFiltered(Set.of(), null, null, null).isEmpty());
        assertThrows(NullPointerException.class, () -> prodRepo.findActiveFiltered(null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> prodRepo.findActiveFiltered(activeCats, null, p500, p100));
        assertThrows(IllegalArgumentException.class, () -> prodRepo.findActiveFiltered(Set.of(), null, p500, p100));
    }

    @Test
    void couponReviewAndSnapshotRepositoriesWorkCorrectly() {
        InMemoryCouponRepository couponRepo = new InMemoryCouponRepository();
        Coupon coupon = new Coupon("SAVE10", 10, new Money(BigDecimal.TEN, "IRR"),
                new Money(BigDecimal.ONE, "IRR"), LocalDate.now().plusDays(1));
        couponRepo.save(coupon);
        assertEquals(coupon, couponRepo.findByCode(" save10 ").orElseThrow());

        InMemoryReviewRepository reviewRepo = new InMemoryReviewRepository();
        assertTrue(reviewRepo.findByProductId("prod-1").isEmpty());
        Review review = new Review("rev-1", "usr-1", "Ali", "prod-1", 5, "Great!", LocalDateTime.now());
        reviewRepo.addReview(review);
        assertEquals(List.of(review), reviewRepo.findByProductId("prod-1"));

        InMemoryCheckoutSnapshotRepository snapRepo = new InMemoryCheckoutSnapshotRepository();
        CartItem item = new CartItem("prod-1", "Clean Code", new Money(BigDecimal.TEN, "IRR"), new Quantity(2));
        snapRepo.saveSnapshot("ord-1", List.of(item));
        assertEquals(List.of(item), snapRepo.removeSnapshot("ord-1").orElseThrow());
        assertTrue(snapRepo.removeSnapshot("ord-1").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> snapRepo.saveSnapshot(" ", List.of(item)));
        assertThrows(IllegalArgumentException.class, () -> snapRepo.removeSnapshot(null));
        assertThrows(NullPointerException.class, () -> snapRepo.saveSnapshot("ord-2", null));
    }

    @Test
    void credentialSessionAndPasswordResetRepositoriesWorkCorrectly() {
        InMemoryCredentialRepository credRepo = new InMemoryCredentialRepository();
        credRepo.savePasswordHash("usr-1", "hash123");
        assertEquals("hash123", credRepo.findPasswordHashByUserId("usr-1").orElseThrow());
        assertTrue(credRepo.findPasswordHashByUserId("missing").isEmpty());

        InMemorySessionRepository sessionRepo = new InMemorySessionRepository();
        sessionRepo.saveSession("tok-1", "usr-1");
        sessionRepo.saveSession("tok-2", "usr-1");
        sessionRepo.saveSession("tok-3", "usr-2");
        assertEquals("usr-1", sessionRepo.findUserIdByToken("tok-1").orElseThrow());
        assertTrue(sessionRepo.findUserIdByToken(" ").isEmpty());
        sessionRepo.removeSession("tok-1");
        assertTrue(sessionRepo.findUserIdByToken("tok-1").isEmpty());
        sessionRepo.removeAllSessionsForUser("usr-1");
        assertTrue(sessionRepo.findUserIdByToken("tok-2").isEmpty());
        assertEquals("usr-2", sessionRepo.findUserIdByToken("tok-3").orElseThrow());

        InMemoryPasswordResetRepository resetRepo = new InMemoryPasswordResetRepository();
        PasswordResetRepository.ResetToken token = new PasswordResetRepository.ResetToken("h", LocalDateTime.now().plusMinutes(10));
        resetRepo.saveResetToken("usr-1", token);
        assertEquals(token, resetRepo.findResetToken("usr-1").orElseThrow());
        resetRepo.removeResetToken("usr-1");
        assertTrue(resetRepo.findResetToken("usr-1").isEmpty());
    }
}
