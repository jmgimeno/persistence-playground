package cat.udl.eps.amp.bookshop.dao;

import cat.udl.eps.amp.bookshop.TestDatabase;

class JdbcBookDAOTest extends BookDAOContract {

    private final TestDatabase db = TestDatabase.withBooks();
    private final BookDAO dao = new JdbcBookDAO(db.dataSource);

    @Override
    BookDAO dao() { return dao; }
}
