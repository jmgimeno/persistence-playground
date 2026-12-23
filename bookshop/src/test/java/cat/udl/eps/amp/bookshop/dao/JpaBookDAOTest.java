package cat.udl.eps.amp.bookshop.dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;

import java.sql.SQLException;
import java.util.Map;

class JpaBookDAOTest extends BookDAOContract {

    private final TestDatabase db = new TestDatabase();
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("bookshop",
            Map.of("jakarta.persistence.jdbc.url", db.url));
    private final BookDAO dao = new JpaBookDAO(factory);

    @Override
    BookDAO dao() { return dao; }

    @AfterEach
    void close() throws SQLException {
        factory.close();
        db.close();
    }
}
