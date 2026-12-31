package cat.udl.eps.amp.bookshop.repository;

import cat.udl.eps.amp.bookshop.TestDatabase;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EntityLifeCycleTest {

    private static final BigDecimal TWENTY = new BigDecimal("20.00");

    private final TestDatabase db = TestDatabase.withBooks();
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("bookshop",
            db.jpaProperties());
    private final EntityManager em = factory.createEntityManager();

    @AfterEach
    void close() {
        em.close();
        factory.close();
    }

    @Test
    void new_managed_removed() {
        var book = new Book("1", "A new book", TWENTY, null, 1);
        em.getTransaction().begin();
        assertFalse(em.contains(book));                 // new
        em.persist(book);
        assertTrue(em.contains(book));                  // managed
        em.remove(book);
        assertFalse(em.contains(book));                 // removed
        em.getTransaction().commit();
        assertNull(em.find(Book.class, book.getId()));
    }

    @Test
    void a_removed_object_still_has_its_id() {
        em.getTransaction().begin();
        var dune = em.find(Book.class, 1L);
        em.remove(dune);
        em.getTransaction().commit();                   // the row is not there any more…
        assertEquals(1L, dune.getId());                 // …but the object is, and so is its id
        em.getTransaction().begin();
        assertThrows(EntityExistsException.class, () -> em.persist(dune));   // "detached entity"
        em.getTransaction().rollback();
        dune.setId(null);
        em.getTransaction().begin();
        em.persist(dune);                               // now it is new: another row, another id
        em.getTransaction().commit();
        assertNotEquals(1L, dune.getId());
    }

    @Test
    void persist_undoes_a_remove_before_the_commit() {
        em.getTransaction().begin();
        var dune = em.find(Book.class, 1L);
        em.remove(dune);
        em.persist(dune);
        assertTrue(em.contains(dune));                  // managed again
        em.getTransaction().commit();
        assertEquals(new BigDecimal("12.00"), priceInDatabase());
    }

    @Test
    void the_same_row_is_the_same_object() {
        assertSame(em.find(Book.class, 1L), em.find(Book.class, 1L));
        try (var other = factory.createEntityManager()) {
            assertNotSame(em.find(Book.class, 1L), other.find(Book.class, 1L));
        }
    }

    @Test
    void changes_of_a_managed_object_are_saved_on_commit() {
        em.getTransaction().begin();
        em.find(Book.class, 1L).setPrice(TWENTY);       // no call to save it
        em.getTransaction().commit();
        assertEquals(TWENTY, priceInDatabase());
    }

    @Test
    void changes_of_a_detached_object_are_not() {
        em.getTransaction().begin();
        var dune = em.find(Book.class, 1L);
        em.detach(dune);
        dune.setPrice(TWENTY);
        em.getTransaction().commit();
        assertEquals(new BigDecimal("12.00"), priceInDatabase());
    }

    @Test
    void merge_returns_the_managed_copy() {
        var dune = em.find(Book.class, 1L);
        em.detach(dune);
        dune.setPrice(TWENTY);
        em.getTransaction().begin();
        var managed = em.merge(dune);
        assertNotSame(dune, managed);
        assertFalse(em.contains(dune));                 // still detached
        assertTrue(em.contains(managed));
        em.getTransaction().commit();
        assertEquals(TWENTY, priceInDatabase());
    }

    @Test
    void without_a_transaction_nothing_is_saved() {
        var dune = em.find(Book.class, 1L);
        em.detach(dune);
        dune.setPrice(TWENTY);
        assertEquals(TWENTY, em.merge(dune).getPrice()); // it looks right in memory…
        assertEquals(new BigDecimal("12.00"), priceInDatabase());   // …but it is lost
    }

    /** Reads with another entity manager, so that the objects in memory cannot deceive us. */
    private BigDecimal priceInDatabase() {
        try (var other = factory.createEntityManager()) {
            return other.find(Book.class, 1L).getPrice();
        }
    }
}
