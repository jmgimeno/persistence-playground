package cat.udl.eps.amp.bookshop.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** The same search, wrong and right. */
public class BookSearch {

    /** DON'T: the title becomes part of the SQL, so it can change the statement (SQL injection). */
    public static List<String> unsafe(Connection connection, String title) throws SQLException {
        String sql = "SELECT title FROM book WHERE title = '" + title + "'";
        try (var statement = connection.createStatement();
             var rows = statement.executeQuery(sql)) {
            return titles(rows);
        }
    }

    /** The SQL is fixed, and the title travels apart: it is always a value. */
    public static List<String> safe(Connection connection, String title) throws SQLException {
        String sql = "SELECT title FROM book WHERE title = ?";
        try (var statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            try (var rows = statement.executeQuery()) {
                return titles(rows);
            }
        }
    }

    private static List<String> titles(ResultSet rows) throws SQLException {
        var titles = new ArrayList<String>();
        while (rows.next()) {
            titles.add(rows.getString("title"));
        }
        return titles;
    }
}
