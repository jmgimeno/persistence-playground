package cat.udl.eps.amp.bookshop.dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.sql.SQLException;
import java.util.Map;

/** The same DAOs on PostgreSQL: only the URL changes. Skipped if Docker is not running. */
@Testcontainers(disabledWithoutDocker = true)
class PostgresBookDAOTest {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15-alpine");

    private final PGSimpleDataSource dataSource = new PGSimpleDataSource();

    @BeforeEach
    void create() throws SQLException {
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUser(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS sale; DROP TABLE IF EXISTS book");
        }
        Database.create(dataSource);
    }

    @Nested
    class WithJdbc extends BookDAOContract {
        @Override
        BookDAO dao() { return new JdbcBookDAO(dataSource); }
    }

    @Nested
    class WithJpa extends BookDAOContract {
        private EntityManagerFactory factory;

        @BeforeEach
        void open() {
            factory = Persistence.createEntityManagerFactory("bookshop", Map.of(
                    "jakarta.persistence.jdbc.url", postgres.getJdbcUrl(),
                    "jakarta.persistence.jdbc.user", postgres.getUsername(),
                    "jakarta.persistence.jdbc.password", postgres.getPassword()));
        }

        @AfterEach
        void close() { factory.close(); }

        @Override
        BookDAO dao() { return new JpaBookDAO(factory); }
    }
}
