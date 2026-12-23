package cat.udl.eps.amp.bookshop.inheritance;

import cat.udl.eps.amp.bookshop.Tables;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The same classes and the same polymorphic query, over three different sets of tables. */
class InheritanceTest {

    private static final BigDecimal TEN = new BigDecimal("10.00");

    @Test
    void single_table() {
        check("single-table", List.of(new SingleTable.Novel("Dune", TEN, 700), new SingleTable.AudioBook("Emma", TEN, 960)),
                // the columns of the subclasses must accept NULL, although the classes say they are mandatory
                Map.of("item", List.of("id", "kind", "minutes?", "pages?", "price?", "title")));
    }

    @Test
    void joined() {
        check("joined", List.of(new Joined.Novel("Dune", TEN, 700), new Joined.AudioBook("Emma", TEN, 960)),
                Map.of("item", List.of("id", "price?", "title"),
                        "novel", List.of("id", "pages"),
                        "audio_book", List.of("id", "minutes")));
    }

    @Test
    void table_per_class() {
        check("table-per-class", List.of(new TablePerClass.Novel("Dune", TEN, 700), new TablePerClass.AudioBook("Emma", TEN, 960)),
                Map.of("novel", List.of("id", "pages", "price?", "title"),
                        "audio_book", List.of("id", "minutes", "price?", "title")));
    }

    private static void check(String unit, List<?> items, Map<String, List<String>> tables) {
        try (EntityManagerFactory factory = Persistence.createEntityManagerFactory(unit,
                Map.of("jakarta.persistence.jdbc.url", "jdbc:h2:mem:" + UUID.randomUUID()))) {
            factory.runInTransaction(em -> items.forEach(em::persist));
            factory.runInTransaction(em -> {
                assertEquals(tables.entrySet(), Tables.columnsByTable(em).entrySet());
                assertEquals(List.of("Dune", "Emma"),
                        em.createQuery("SELECT i.title FROM Item i ORDER BY i.title", String.class).getResultList());
                assertEquals(List.of("Novel", "AudioBook"),
                        em.createQuery("SELECT i FROM Item i ORDER BY i.title", Object.class).getResultList()
                                .stream().map(i -> i.getClass().getSimpleName()).toList());
            });
        }
    }
}
