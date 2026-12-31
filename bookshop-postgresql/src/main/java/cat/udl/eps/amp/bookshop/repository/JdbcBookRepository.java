package cat.udl.eps.amp.bookshop.repository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookRepository implements BookRepository {

    private final DataSource dataSource;

    public JdbcBookRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT * FROM book ORDER BY id";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            var books = new ArrayList<Book>();
            while (rows.next()) {
                books.add(toBook(rows));
            }
            return books;
        } catch (SQLException e) {
            throw new DataAccessException("cannot read the books", e);
        }
    }

    @Override
    public Optional<Book> findById(long id) {
        String sql = "SELECT * FROM book WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(toBook(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("cannot read book " + id, e);
        }
    }

    @Override
    public void add(Book book) {
        String sql = "INSERT INTO book (isbn, title, price, published_on, stock) VALUES (?, ?, ?, ?, ?)";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setBigDecimal(3, book.getPrice());
            statement.setObject(4, book.getPublishedOn());
            statement.setInt(5, book.getStock());
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                keys.next();
                book.setId(keys.getLong("id"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("cannot add " + book, e);
        }
    }

    @Override
    public void update(Book book) {
        String sql = "UPDATE book SET title = ?, price = ? WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getTitle());
            statement.setBigDecimal(2, book.getPrice());
            statement.setLong(3, book.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("cannot update " + book, e);
        }
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("cannot delete book " + id, e);
        }
    }

    /** From the current row to an object: the translation that JPA will write for us. */
    private static Book toBook(ResultSet row) throws SQLException {
        return new Book(
                row.getLong("id"),
                row.getString("isbn"),
                row.getString("title"),
                row.getBigDecimal("price"),
                row.getObject("published_on", LocalDate.class),
                row.getInt("stock"));
    }
}
