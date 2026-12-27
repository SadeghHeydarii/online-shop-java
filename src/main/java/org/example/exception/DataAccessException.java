package org.example.exception;

/**
 * Signals a failure while reading from or writing to a repository storage backend.
 *
 * <p>This exception indicates that a repository operation did not complete due to a
 * data-access error. It is intentionally distinct from:
 * <ul>
 *   <li>An empty query result ({@code Optional.empty()} or an empty list), which means the
 *       lookup completed successfully and no matching record exists.</li>
 *   <li>A domain or input rule violation ({@link ShopException} or
 *       {@link InvalidInputException}), which represents a business-logic error rather than
 *       a storage failure.</li>
 * </ul>
 *
 * <p>Callers in the service and presentation layers should let this exception propagate
 * distinctly instead of treating it as "not found".
 */
public class DataAccessException extends RuntimeException {

    /**
     * Constructs a new {@code DataAccessException} with the specified detail message.
     *
     * @param message descriptive explanation of the storage failure
     */
    public DataAccessException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code DataAccessException} with the specified detail message and cause.
     *
     * @param message descriptive explanation of the storage failure
     * @param cause   underlying storage error that prevented completion
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
