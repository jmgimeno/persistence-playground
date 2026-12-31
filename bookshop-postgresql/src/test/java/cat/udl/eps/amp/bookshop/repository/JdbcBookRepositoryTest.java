package cat.udl.eps.amp.bookshop.repository;

import cat.udl.eps.amp.bookshop.TestDatabase;

class JdbcBookRepositoryTest extends BookRepositoryContract {

    private final TestDatabase db = TestDatabase.withBooks();
    private final BookRepository books = new JdbcBookRepository(db.dataSource);

    @Override
    BookRepository books() { return books; }
}
