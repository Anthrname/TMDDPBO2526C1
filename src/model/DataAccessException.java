package model;

/**
 * Domain-level persistence exception so presenter and view layers do not depend on java.sql.*.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
