package cat.udl.eps.amp.bookshop.repository;

import java.util.List;
import java.util.Optional;

/**
 * The books, seen from the program: what it needs from the database, without saying how it is done.
 * No method mentions SQL, connections or JPA.
 */
public interface BookRepository {

    List<Book> findAll();

    Optional<Book> findById(long id);

    /** Adds a new book, and gives it the id chosen by the database. */
    void add(Book book);

    /** Saves the changes of a book that is already in the database. */
    void update(Book book);

    void delete(long id);
}
