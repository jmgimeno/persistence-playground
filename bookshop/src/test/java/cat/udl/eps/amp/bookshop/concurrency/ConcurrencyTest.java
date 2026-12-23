package cat.udl.eps.amp.bookshop.concurrency;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.Persistence;
import jakarta.persistence.RollbackException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Two people sell copies of the same book at the same time: one sells 1, and the other 2. */
class ConcurrencyTest {

    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("concurrency",
            Map.of("jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + UUID.randomUUID()));

    @AfterEach
    void close() { factory.close(); }

    @Test
    void without_a_version_one_update_is_lost() {
        var book = new PlainBook(5);
        factory.runInTransaction(em -> em.persist(book));
        try (var ana = begin(); var pau = begin()) {
            var hers = ana.find(PlainBook.class, book.getId());
            var his = pau.find(PlainBook.class, book.getId());       // both read 5
            hers.setStock(hers.getStock() - 1);
            his.setStock(his.getStock() - 2);
            ana.getTransaction().commit();
            pau.getTransaction().commit();                           // no error…
        }
        assertEquals(3, stock(PlainBook.class, book.getId()));       // …but it should be 2
    }

    @Test
    void with_a_version_the_second_one_fails() {
        var book = new VersionedBook("9780441013593", 5);
        factory.runInTransaction(em -> em.persist(book));
        try (var ana = begin(); var pau = begin()) {
            var hers = ana.find(VersionedBook.class, book.getId());
            var his = pau.find(VersionedBook.class, book.getId());
            hers.setStock(hers.getStock() - 1);
            his.setStock(his.getStock() - 2);
            ana.getTransaction().commit();
            var error = assertThrows(RollbackException.class, () -> pau.getTransaction().commit());
            assertInstanceOf(OptimisticLockException.class, error.getCause());
        }
        assertEquals(4, stock(VersionedBook.class, book.getId()));   // Pau must read again, and repeat
    }

    @Test
    void a_hash_code_with_the_generated_id_loses_the_book() {
        var book = new PlainBook(5);
        var books = new HashSet<PlainBook>();
        books.add(book);                                             // id == null
        factory.runInTransaction(em -> em.persist(book));            // now it has an id
        assertFalse(books.contains(book));                           // it is inside, but not found
    }

    @Test
    void a_hash_code_with_the_natural_key_does_not() {
        var book = new VersionedBook("9780441013593", 5);
        var books = new HashSet<VersionedBook>();
        books.add(book);
        factory.runInTransaction(em -> em.persist(book));
        assertTrue(books.contains(book));
    }

    private EntityManager begin() {
        var em = factory.createEntityManager();
        em.getTransaction().begin();
        return em;
    }

    private int stock(Class<?> entity, long id) {
        return factory.callInTransaction(em -> em.createQuery(
                        "SELECT b.stock FROM " + entity.getSimpleName() + " b WHERE b.id = :id", Integer.class)
                .setParameter("id", id).getSingleResult());
    }
}
