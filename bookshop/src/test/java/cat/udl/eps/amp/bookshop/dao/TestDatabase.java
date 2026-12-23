package cat.udl.eps.amp.bookshop.dao;

import org.h2.jdbcx.JdbcConnectionPool;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

/** A new in-memory database, alive until it is closed. */
class TestDatabase implements AutoCloseable {

    final String url = "jdbc:h2:mem:" + UUID.randomUUID();
    final JdbcConnectionPool pool = JdbcConnectionPool.create(url, "sa", "");
    private final Connection keepAlive;

    TestDatabase() {
        try {
            keepAlive = pool.getConnection();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        Database.create(pool);
    }

    @Override
    public void close() throws SQLException {
        keepAlive.close();
        pool.dispose();
    }
}
