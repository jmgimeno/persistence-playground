package cat.udl.eps.amp.bookshop.pool;

import cat.udl.eps.amp.bookshop.repository.Database;
import com.zaxxer.hikari.HikariDataSource;
import org.postgresql.ds.PGSimpleDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;

/** The same small query many times: opening a connection each time, and reusing them with HikariCP. */
public class Main {

    private static final int TIMES = 500;

    public static void main(String[] args) throws SQLException {
        var direct = new PGSimpleDataSource();            // getConnection() opens a new one
        direct.setUrl(Database.URL);
        direct.setUser(Database.USER);
        direct.setPassword(Database.PASSWORD);

        try (var pool = new HikariDataSource()) {         // getConnection() lends one that is already open
            pool.setDataSource(direct);
            milliseconds(direct);                         // the first round only warms up Java
            milliseconds(pool);
            System.out.printf("A new connection each time: %.2f ms per query%n", milliseconds(direct));
            System.out.printf("With the pool:              %.2f ms per query%n", milliseconds(pool));
        }
    }

    private static double milliseconds(DataSource dataSource) throws SQLException {
        long start = System.nanoTime();
        for (int i = 0; i < TIMES; i++) {
            try (var connection = dataSource.getConnection();
                 var statement = connection.createStatement()) {
                statement.execute("SELECT 1");
            }
        }
        return (System.nanoTime() - start) / 1e6 / TIMES;
    }
}
