package cat.udl.eps.amp.bookshop.dao;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** Creates the tables, and the first books, of the DAO examples. */
public class Database {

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
