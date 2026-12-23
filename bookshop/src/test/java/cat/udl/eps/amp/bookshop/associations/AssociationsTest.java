package cat.udl.eps.amp.bookshop.associations;

import cat.udl.eps.amp.bookshop.Tables;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class AssociationsTest {

    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("associations",
            Map.of("jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + UUID.randomUUID()));
    private final Statistics statistics = factory.unwrap(SessionFactory.class).getStatistics();

    @AfterEach
    void close() { factory.close(); }

    private void inTransaction(Consumer<EntityManager> work) { factory.runInTransaction(work::accept); }

    @Test
    void the_tables() {
        inTransaction(em -> assertEquals(Map.of(
                "author", List.of("id", "name?"),
                "book", List.of("id", "title?"),
                "book_author", List.of("author_id", "book_id"),
                "review", List.of("book_id?", "id", "stars"),
                "customer", List.of("city?", "id", "name?", "street?", "zip?"),
                "customer_phone", List.of("customer_id", "phones_id"),
                "phone", List.of("id", "number?"),
                "loyalty_card", List.of("customer_id?", "id", "points"),
                "orders", List.of("customer_id?", "id"),
                "order_line", List.of("book_id?", "id", "order_id?", "quantity")
        ).entrySet(), Tables.columnsByTable(em).entrySet()));
    }

    @Test
    void only_the_owning_side_is_saved() {
        inTransaction(em -> {
            var book = new Book("Good Omens");
            var pratchett = new Author("Terry Pratchett");
            var gaiman = new Author("Neil Gaiman");
            em.persist(book); em.persist(pratchett); em.persist(gaiman);
            book.getAuthors().add(pratchett);          // owning side: saved
            gaiman.getBooks().add(book);               // inverse side only: ignored!
        });
        inTransaction(em -> {
            var book = em.createQuery("SELECT b FROM Book b", Book.class).getSingleResult();
            assertEquals(List.of("Terry Pratchett"), book.getAuthors().stream().map(Author::getName).toList());
        });
    }

    @Test
    void the_lines_live_and_die_with_their_order() {
        inTransaction(em -> {
            var dune = new Book("Dune");
            em.persist(dune);
            var order = new Order(null);
            order.addLine(dune, 1);
            order.addLine(dune, 2);
            em.persist(order);                         // cascade: also persists the lines
        });
        assertEquals(2, count("OrderLine"));
        inTransaction(em -> onlyOrder(em).getLines().removeFirst());   // orphanRemoval
        assertEquals(1, count("OrderLine"));
        inTransaction(em -> em.remove(onlyOrder(em)));
        assertEquals(0, count("OrderLine"));
        assertEquals(1, count("Book"));                // no cascade towards the book
    }

    @Test
    void the_other_associations_are_saved_and_read() {
        inTransaction(em -> {
            var anna = new Customer("Anna", new Address("Major 1", "Lleida", "25007"));
            anna.getPhones().add(new Phone("600 000 000"));
            em.persist(anna);
            em.persist(new LoyaltyCard(anna));
            var dune = new Book("Dune");
            dune.getReviews().add(new Review(5));
            em.persist(dune);
        });
        inTransaction(em -> {
            var anna = em.createQuery("SELECT c FROM Customer c", Customer.class).getSingleResult();
            assertEquals("Lleida", anna.getAddress().city());
            assertEquals(1, anna.getPhones().size());
            assertSame(anna, anna.getCard().getCustomer());
            var dune = em.createQuery("SELECT b FROM Book b", Book.class).getSingleResult();
            assertEquals(5, dune.getReviews().getFirst().getStars());
        });
    }

    @Test
    void a_lazy_association_needs_an_open_entity_manager() {
        saveThreeOrders();
        Order order;
        try (var em = factory.createEntityManager()) {
            order = em.createQuery("SELECT o FROM Order o", Order.class).getResultList().getFirst();
        }
        assertThrows(LazyInitializationException.class, () -> order.getCustomer().getName());
    }

    @Test
    void the_n_plus_1_problem() {
        inTransaction(em -> {
            for (String title : List.of("Dune", "Emma", "Persuasion")) {
                var book = new Book(title);
                var author = new Author("The author of " + title);
                em.persist(book);
                em.persist(author);
                book.addAuthor(author);
            }
        });
        // one query for the books, and one more for the authors of each book
        assertEquals(1 + 3, statementsToPrintAuthors("SELECT b FROM Book b"));
        // everything at once, with a join
        assertEquals(1, statementsToPrintAuthors("SELECT b FROM Book b JOIN FETCH b.authors"));
    }

    @Test
    void the_inverse_side_of_a_one_to_one_is_always_loaded() {
        saveThreeOrders();
        // Customer has no column that says whether there is a card, so JPA must go and look for it.
        assertEquals(1 + 3, statementsToRead("SELECT c FROM Customer c"));
        assertEquals(1, statementsToRead("SELECT c FROM Customer c LEFT JOIN FETCH c.card"));
    }

    /** Three orders, of three different customers. */
    private void saveThreeOrders() {
        inTransaction(em -> {
            for (String name : List.of("Anna", "Joan", "Pau")) {
                var customer = new Customer(name, null);
                em.persist(customer);
                em.persist(new Order(customer));
            }
        });
    }

    private long statementsToPrintAuthors(String query) {
        statistics.clear();
        inTransaction(em -> em.createQuery(query, Book.class).getResultList()
                .forEach(book -> assertEquals(1, book.getAuthors().size())));
        return statistics.getPrepareStatementCount();
    }

    private long statementsToRead(String query) {
        statistics.clear();
        inTransaction(em -> assertEquals(3, em.createQuery(query, Customer.class).getResultList().size()));
        return statistics.getPrepareStatementCount();
    }

    private Order onlyOrder(EntityManager em) {
        return em.createQuery("SELECT o FROM Order o", Order.class).getSingleResult();
    }

    private long count(String entity) {
        return factory.callInTransaction(em ->
                em.createQuery("SELECT count(x) FROM " + entity + " x", Long.class).getSingleResult());
    }
}
