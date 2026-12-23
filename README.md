# persistence-playground

Basic example of

- H2 DataBase
- DAO Pattern
- JDBC
- JPA
- Flyway

## `bookshop`

The examples of the topic *Relational data access from Java*: one small bookshop, step by step.

| Package | What to look at |
| --- | --- |
| `dao` | One interface, `BookDAO`, and two implementations: `JdbcBookDAO` and `JpaBookDAO`. SQL injection (`BookSearch`), a transaction (`Sales`) and the life cycle of an entity (`EntityLifeCycleTest`) |
| `associations` | 1:1, 1:N, N:1 and N:M, in one and in both directions; lazy loading and the N+1 problem (`AssociationsTest`) |
| `inheritance` | The same classes with the three strategies: single table, joined and table per class |

You only need a JDK (21 or later). The database is H2, in memory: there is nothing to install.

```
./gradlew :bookshop:run --args=jdbc     # the DAO with JDBC
./gradlew :bookshop:run --args=jpa      # the same program with JPA, showing the SQL it sends
./gradlew :bookshop:tables              # the tables that JPA creates from the classes
./gradlew :bookshop:test                # everything; the PostgreSQL tests need Docker
```
