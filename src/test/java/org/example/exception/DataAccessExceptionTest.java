package org.example.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DataAccessException Tests")
class DataAccessExceptionTest {

    @Test
    @DisplayName("Message-only constructor stores message without cause")
    void messageConstructorPreservesMessage() {
        DataAccessException ex = new DataAccessException("storage read failed");

        assertEquals("storage read failed", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    @DisplayName("Message-and-cause constructor preserves both values")
    void messageAndCauseConstructorPreservesValues() {
        Throwable root = new IllegalStateException("connection lost");
        DataAccessException ex = new DataAccessException("storage write failed", root);

        assertEquals("storage write failed", ex.getMessage());
        assertSame(root, ex.getCause());
    }

    @Test
    @DisplayName("DataAccessException is a RuntimeException distinct from ShopException and IllegalArgumentException")
    void hierarchyDistinguishesDataAccessFromDomainAndInputErrors() {
        DataAccessException ex = new DataAccessException("repository failure");

        assertTrue(RuntimeException.class.isAssignableFrom(DataAccessException.class));
        assertFalse(ShopException.class.isAssignableFrom(DataAccessException.class));
        assertFalse(IllegalArgumentException.class.isAssignableFrom(DataAccessException.class));

        assertTrue(ex instanceof RuntimeException);
        assertFalse(ShopException.class.isInstance(ex));
        assertFalse(IllegalArgumentException.class.isInstance(ex));
    }
}
