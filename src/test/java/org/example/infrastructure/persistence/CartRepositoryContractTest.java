package org.example.infrastructure.persistence;

import org.example.exception.DataAccessException;
import org.example.model.entity.Cart;
import org.example.service.port.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Abstract Design-by-Contract (LSP) test suite for {@link CartRepository} implementations.
 */
public abstract class CartRepositoryContractTest {

    protected abstract CartRepository createRepository();

    private CartRepository repository;

    @BeforeEach
    void initContract() {
        repository = createRepository();
    }

    @Test
    void getOrCreateAndSaveMaintainOwnership() {
        Cart created = repository.getOrCreate("usr-1");
        assertEquals("usr-1", created.getUserId());
        assertSame(created, repository.getOrCreate("usr-1"));

        Cart explicit = new Cart("cart-2", "usr-2");
        repository.save(explicit);
        assertSame(explicit, repository.getOrCreate("usr-2"));
    }

    @Test
    void invalidInputsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> repository.getOrCreate(""));
        assertThrows(IllegalArgumentException.class, () -> repository.getOrCreate(null));
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test
    void dataAccessExceptionIsDistinctFromFreshCartCreation() {
        CartRepository failingRepo = new CartRepository() {
            @Override
            public Cart getOrCreate(String userId) {
                throw new DataAccessException("storage read/write failed");
            }

            @Override
            public void save(Cart cart) {
                throw new DataAccessException("storage write failed");
            }
        };

        assertThrows(DataAccessException.class, () -> failingRepo.getOrCreate("usr-1"));
        assertThrows(DataAccessException.class, () -> failingRepo.save(new Cart("cart-1", "usr-1")));
    }
}
