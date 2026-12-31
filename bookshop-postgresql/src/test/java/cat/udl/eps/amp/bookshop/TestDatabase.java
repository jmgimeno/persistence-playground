package cat.udl.eps.amp.bookshop;

import cat.udl.eps.amp.bookshop.repository.Database;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A new database for each test, so that no test sees the data of another one.
 * All of them are in one PostgreSQL, which Testcontainers starts with the first test, in a free port;
 * nobody stops it: Testcontainers removes it when the program that runs the tests ends.
 */
public class TestDatabase {

    private static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19-alpine");
    private static final AtomicInteger count = new AtomicInteger();

    static { postgres.start(); }

    public final String url;
    public final DataSource dataSource;

    private TestDatabase() {
        String name = "test" + count.incrementAndGet();
        try (var connection = postgres.createConnection("");
             var statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE " + name);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        var source = new PGSimpleDataSource();
        source.setServerNames(new String[]{postgres.getHost()});
        source.setPortNumbers(new int[]{postgres.getFirstMappedPort()});
        source.setDatabaseName(name);
        source.setUser(postgres.getUsername());
        source.setPassword(postgres.getPassword());
        dataSource = source;
        url = source.getURL();
    }

    /** Without tables: JPA, or Flyway, will create them. */
    public static TestDatabase empty() { return new TestDatabase(); }

    /** With the tables and the books of schema.sql. */
    public static TestDatabase withBooks() {
        var database = new TestDatabase();
        Database.create(database.dataSource);
        return database;
    }

    /** What changes with respect to persistence.xml. */
    public Map<String, String> jpaProperties() {
        return Map.of(
                "jakarta.persistence.jdbc.url", url,
                "jakarta.persistence.jdbc.user", postgres.getUsername(),
                "jakarta.persistence.jdbc.password", postgres.getPassword());
    }
}
