package cat.udl.eps.amp.bookshop.dao;

import org.junit.jupiter.api.AfterEach;

import java.sql.SQLException;

class JdbcBookDAOTest extends BookDAOContract {

    private final TestDatabase db = new TestDatabase();
    private final BookDAO dao = new JdbcBookDAO(db.pool);

    @Override
    BookDAO dao() { return dao; }

    @AfterEach
    void close() throws SQLException { db.close(); }
}
