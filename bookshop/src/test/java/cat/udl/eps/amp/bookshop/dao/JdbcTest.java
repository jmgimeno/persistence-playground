package cat.udl.eps.amp.bookshop.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcTest {

    private final TestDatabase db = new TestDatabase();
    private Connection connection;

    @BeforeEach
    void open() throws SQLException { connection = db.pool.getConnection(); }

    @AfterEach
    void close() throws SQLException { connection.close(); db.close(); }

    @Test
    void sql_injection() throws SQLException {
        String attack = "x' OR '1'='1";
        assertEquals(List.of("Dune", "Emma"), BookSearch.unsafe(connection, attack));   // every book!
        assertEquals(List.of(), BookSearch.safe(connection, attack));
        assertEquals(List.of("Dune"), BookSearch.safe(connection, "Dune"));
    }

    @Test
    void a_sale_changes_both_tables() throws SQLException {
        Sales.sell(connection, 1, 2);
        assertEquals(1, number("SELECT count(*) FROM sale"));
        assertEquals(3, number("SELECT stock FROM book WHERE id = 1"));
    }

    @Test
    void a_failed_sale_changes_neither() {
        assertThrows(SQLException.class, () -> Sales.sell(connection, 1, 100));
        assertEquals(0, number("SELECT count(*) FROM sale"));      // the INSERT was undone
        assertEquals(5, number("SELECT stock FROM book WHERE id = 1"));
    }

    private int number(String sql) {
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getInt(1);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
