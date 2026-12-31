package cat.udl.eps.amp.bookshop.migrations;

import cat.udl.eps.amp.bookshop.TestDatabase;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MigrationsTest {

    private final TestDatabase db = TestDatabase.empty();

    private int migrateTo(String version) {
        return Flyway.configure().dataSource(db.dataSource).target(version).load().migrate().migrationsExecuted;
    }

    @Test
    void each_migration_is_applied_only_once() {
        assertEquals(2, migrateTo("latest"));
        assertEquals(0, migrateTo("latest"));
    }

    @Test
    void the_data_survives_the_change_of_the_tables() throws SQLException {
        migrateTo("1");
        var before = read("SELECT title || ', ' || author FROM book ORDER BY title");
        assertEquals(1, migrateTo("2"));                 // only the one that was missing
        assertEquals(before, read("""
                SELECT title || ', ' || name FROM book JOIN author ON author.id = author_id
                ORDER BY title"""));
        assertEquals(List.of("Frank Herbert", "Jane Austen"), read("SELECT name FROM author ORDER BY name"));
    }

    private List<String> read(String sql) throws SQLException {
        try (var connection = db.dataSource.getConnection();
             var rows = connection.createStatement().executeQuery(sql)) {
            var values = new ArrayList<String>();
            while (rows.next()) values.add(rows.getString(1));
            return values;
        }
    }
}
