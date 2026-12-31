package cat.udl.eps.amp.bookshop.repository;

import java.sql.Connection;
import java.sql.SQLException;

/** A JDBC transaction: two statements, and both take effect or neither does. */
public class Sales {

    public static void sell(Connection connection, long bookId, int quantity) throws SQLException {
        connection.setAutoCommit(false);
        try (var insert = connection.prepareStatement(
                     "INSERT INTO sale (book_id, quantity) VALUES (?, ?)");
             var update = connection.prepareStatement(
                     "UPDATE book SET stock = stock - ? WHERE id = ?")) {
            insert.setLong(1, bookId);
            insert.setInt(2, quantity);
            insert.executeUpdate();
            update.setInt(1, quantity);
            update.setLong(2, bookId);
            update.executeUpdate();            // fails if the stock would be negative
            connection.commit();               // both…
        } catch (SQLException e) {
            connection.rollback();             // …or neither
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}
