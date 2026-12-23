package cat.udl.eps.amp.bookshop.dao;

import jakarta.persistence.Persistence;
import org.h2.jdbcx.JdbcConnectionPool;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The same program with the two implementations: {@code --args=jdbc} or {@code --args=jpa}. */
public class Main {

    static final String URL = "jdbc:h2:mem:bookshop";

    public static void main(String[] args) {
        var pool = JdbcConnectionPool.create(URL, "sa", "");
        // An in-memory database disappears with its last connection: keep one open.
        try (var keepAlive = pool.getConnection()) {
            Database.create(pool);
            if (args.length > 0 && args[0].equals("jpa")) {
                try (var factory = Persistence.createEntityManagerFactory("bookshop")) {
                    run(new JpaBookDAO(factory));
                }
            } else {
                run(new JdbcBookDAO(pool));
            }
        } catch (java.sql.SQLException e) {
            throw new DataAccessException("cannot connect", e);
        } finally {
            pool.dispose();
        }
    }

    /** Knows only the interface. */
    static void run(BookDAO books) {
        var hobbit = new Book("9780261102217", "The Hobit",
                new BigDecimal("11.50"), LocalDate.of(1937, 9, 21), 4);
        books.add(hobbit);
        System.out.println("Added with id " + hobbit.getId());

        hobbit.setTitle("The Hobbit");
        books.update(hobbit);

        books.delete(2);
        books.findAll().forEach(System.out::println);
    }
}
