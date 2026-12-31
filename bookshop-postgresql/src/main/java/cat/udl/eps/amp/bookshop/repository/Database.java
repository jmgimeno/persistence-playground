package cat.udl.eps.amp.bookshop.repository;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Creates the tables, and the first books, of the repository examples. */
public class Database {

    // The PostgreSQL of compose.yaml; persistence.xml has the same values.
    public static final String URL = "jdbc:postgresql://localhost:5432/bookshop";
    public static final String USER = "bookshop";
    public static final String PASSWORD = "bookshop";

    public static void create(DataSource dataSource) {
        try (var script = Database.class.getResourceAsStream("/schema.sql");
             var connection = dataSource.getConnection();
             var statement = connection.createStatement()) {
            statement.execute(new String(script.readAllBytes(), StandardCharsets.UTF_8));
        } catch (SQLException e) {
            throw new DataAccessException("cannot create the tables", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
