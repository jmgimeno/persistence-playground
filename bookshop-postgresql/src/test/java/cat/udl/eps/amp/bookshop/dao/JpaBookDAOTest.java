package cat.udl.eps.amp.bookshop.dao;

import cat.udl.eps.amp.bookshop.TestDatabase;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;

class JpaBookDAOTest extends BookDAOContract {

    private final TestDatabase db = TestDatabase.withBooks();
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("bookshop",
            db.jpaProperties());
    private final BookDAO dao = new JpaBookDAO(factory);

    @Override
    BookDAO dao() { return dao; }

    @AfterEach
    void close() {
        factory.close();
    }
}
