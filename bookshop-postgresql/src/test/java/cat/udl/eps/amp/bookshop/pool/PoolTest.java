package cat.udl.eps.amp.bookshop.pool;

import cat.udl.eps.amp.bookshop.TestDatabase;
import cat.udl.eps.amp.bookshop.repository.Book;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class PoolTest {

    private final TestDatabase db = TestDatabase.withBooks();
    private final HikariDataSource pool = new HikariDataSource();

    @BeforeEach
    void configure() {
        pool.setDataSource(db.dataSource);
        pool.setMaximumPoolSize(2);
        pool.setConnectionTimeout(300);        // milliseconds waiting for a free connection
    }

    @AfterEach
    void close() { pool.close(); }

    @Test
    void without_a_pool_each_connection_is_a_new_process_in_the_server() throws SQLException {
        assertNotEquals(serverProcess(db.dataSource), serverProcess(db.dataSource));
    }

    @Test
    void close_returns_the_connection_and_it_is_used_again() throws SQLException {
        pool.setMaximumPoolSize(1);
        assertEquals(serverProcess(pool), serverProcess(pool));
    }

    @Test
    void a_returned_connection_forgets_what_was_not_committed() throws SQLException {
        pool.setMaximumPoolSize(1);
        try (var connection = pool.getConnection(); var statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.execute("DELETE FROM book");
        }                                      // neither commit nor rollback
        try (var connection = pool.getConnection()) {
            assertTrue(connection.getAutoCommit());
            assertEquals(2, number(connection.createStatement().executeQuery("SELECT count(*) FROM book")));
        }
    }

    @Test
    void connections_that_are_not_closed_exhaust_the_pool() throws SQLException {
        var first = pool.getConnection();
        pool.getConnection();                  // nobody closes them
        assertThrows(SQLTransientConnectionException.class, pool::getConnection);   // after 300 ms
        first.close();
        pool.getConnection().close();          // now there is one again
    }

    @Test
    void jpa_can_use_hikari_too() {
        var properties = new HashMap<>(db.jpaProperties());
        properties.put("hibernate.hikari.maximumPoolSize", "1");      // with the module hibernate-hikaricp
        properties.put("hibernate.hikari.connectionTimeout", "300");
        try (var factory = Persistence.createEntityManagerFactory("bookshop", properties);
             var ana = factory.createEntityManager(); var pau = factory.createEntityManager()) {
            ana.getTransaction().begin();
            ana.find(Book.class, 1L);                                 // Ana has the only connection
            var error = assertThrows(PersistenceException.class, () -> pau.find(Book.class, 1L));
            assertInstanceOf(SQLTransientConnectionException.class, error.getCause());
            ana.getTransaction().commit();                            // it goes back to the pool
            assertNotNull(pau.find(Book.class, 1L));
        }
    }

    /** PostgreSQL has one process for each connection; this is its number. */
    private static int serverProcess(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            return number(statement.executeQuery("SELECT pg_backend_pid()"));
        }
    }

    private static int number(ResultSet rows) throws SQLException {
        rows.next();
        return rows.getInt(1);
    }
}
