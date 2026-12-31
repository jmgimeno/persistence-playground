package cat.udl.eps.amp.bookshop.repository;

/** Hides the exception of each technology, so that {@link BookRepository} does not depend on any. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
