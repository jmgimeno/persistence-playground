package cat.udl.eps.amp.bookshop.repository;

import cat.udl.eps.amp.bookshop.TestDatabase;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;

class JpaBookRepositoryTest extends BookRepositoryContract {

    private final TestDatabase db = TestDatabase.withBooks();
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory("bookshop",
            db.jpaProperties());
    private final BookRepository books = new JpaBookRepository(factory);

    @Override
    BookRepository books() { return books; }

    @AfterEach
    void close() {
        factory.close();
    }
}
