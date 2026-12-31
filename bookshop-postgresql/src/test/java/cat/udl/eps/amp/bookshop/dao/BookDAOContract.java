package cat.udl.eps.amp.bookshop.dao;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** What any BookDAO must do. Each implementation runs the same tests. */
abstract class BookDAOContract {

    abstract BookDAO dao();

    private static Book hobbit() {
        return new Book("9780261102217", "The Hobbit",
                new BigDecimal("11.50"), LocalDate.of(1937, 9, 21), 4);
    }

    @Test
    void finds_the_initial_books() {
        assertEquals(List.of("Dune", "Emma"), dao().findAll().stream().map(Book::getTitle).toList());
    }

    @Test
    void finds_a_book_with_all_its_fields() {
        var dune = dao().findById(1).orElseThrow();
        assertEquals("9780441013593", dune.getIsbn());
        assertEquals(new BigDecimal("12.00"), dune.getPrice());
        assertEquals(LocalDate.of(1965, 8, 1), dune.getPublishedOn());
        assertEquals(5, dune.getStock());
    }

    @Test
    void a_missing_book_is_an_empty_optional() {
        assertTrue(dao().findById(999).isEmpty());
    }

    @Test
    void a_new_book_receives_an_id() {
        var book = hobbit();
        assertNull(book.getId());
        dao().add(book);
        assertNotNull(book.getId());
        assertEquals("The Hobbit", dao().findById(book.getId()).orElseThrow().getTitle());
    }

    @Test
    void an_update_reaches_the_database() {
        var dune = dao().findById(1).orElseThrow();
        dune.setPrice(new BigDecimal("15.00"));
        assertEquals(new BigDecimal("12.00"), dao().findById(1).orElseThrow().getPrice());
        dao().update(dune);
        assertEquals(new BigDecimal("15.00"), dao().findById(1).orElseThrow().getPrice());
    }

    @Test
    void a_deleted_book_is_gone() {
        dao().delete(1);
        assertTrue(dao().findById(1).isEmpty());
    }

    @Test
    void both_technologies_fail_with_the_same_exception() {
        dao().add(hobbit());
        assertThrows(DataAccessException.class, () -> dao().add(hobbit()));   // repeated isbn
    }
}
