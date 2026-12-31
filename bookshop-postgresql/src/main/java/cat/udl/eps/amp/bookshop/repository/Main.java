package cat.udl.eps.amp.bookshop.repository;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The same program with the two implementations: {@code --args=jdbc} or {@code --args=jpa}. */
public class Main {

    public static void main(String[] args) {
        try (var pool = new HikariDataSource()) {
            pool.setJdbcUrl(Database.URL);
            pool.setUsername(Database.USER);
            pool.setPassword(Database.PASSWORD);
            Database.create(pool);
            if (args.length > 0 && args[0].equals("jpa")) {
                try (var factory = Persistence.createEntityManagerFactory("bookshop")) {
                    run(new JpaBookRepository(factory));
                }
            } else {
                run(new JdbcBookRepository(pool));
            }
        }
    }

    /** Knows only the interface. */
    static void run(BookRepository books) {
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
