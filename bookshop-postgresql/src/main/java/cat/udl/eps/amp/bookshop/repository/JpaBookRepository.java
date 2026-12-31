package cat.udl.eps.amp.bookshop.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class JpaBookRepository implements BookRepository {

    private final EntityManagerFactory factory;

    public JpaBookRepository(EntityManagerFactory factory) {
        this.factory = factory;
    }

    @Override
    public List<Book> findAll() {
        return inTransaction(em ->
                em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class).getResultList());
    }

    @Override
    public Optional<Book> findById(long id) {
        return inTransaction(em -> Optional.ofNullable(em.find(Book.class, id)));
    }

    @Override
    public void add(Book book) {
        inTransaction(em -> {
            em.persist(book);              // book becomes managed, and receives its id
            return null;
        });
    }

    @Override
    public void update(Book book) {
        inTransaction(em -> em.merge(book));   // book is detached: merge copies its state
    }

    @Override
    public void delete(long id) {
        inTransaction(em -> {
            Book book = em.find(Book.class, id);
            if (book != null) em.remove(book);
            return null;
        });
    }

    /** One entity manager and one transaction per operation: commit, or rollback if it fails. */
    private <T> T inTransaction(Function<EntityManager, T> work) {
        try {
            return factory.callInTransaction(work::apply);
        } catch (PersistenceException e) {
            throw new DataAccessException("database operation failed", e);
        }
    }
}
