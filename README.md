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
| `concurrency` | Two people change the same book: the lost update, and `@Version`; `equals` and `hashCode` of an entity (`ConcurrencyTest`) |

You only need a JDK (21 or later). The database is H2, in memory: there is nothing to install.

```
./gradlew :bookshop:run --args=jdbc     # the DAO with JDBC
./gradlew :bookshop:run --args=jpa      # the same program with JPA, showing the SQL it sends
./gradlew :bookshop:tables              # the tables that JPA creates from the classes, and the SQL of a polymorphic query
./gradlew :bookshop:test                # everything; the PostgreSQL tests need Docker
```

## `bookshop-nosql`

The same bookshop with two NoSQL databases, each with its own Java driver.

| Package | What to look at |
| --- | --- |
| `mongodb` | An order is one document: from records to documents, queries on nested fields, an update, an aggregation pipeline and an index; old documents that do not fit the record (`ImplicitSchemaTest`) |
| `neo4j` | People, authors and books as a graph: Cypher with parameters, and a transaction |

The tests start the databases by themselves with Testcontainers; you only need Docker running. To run the
examples by hand, start them with Docker Compose:

```
./gradlew :bookshop-nosql:test

docker compose -f bookshop-nosql/compose.yaml up -d --wait
./gradlew :bookshop-nosql:mongodb
./gradlew :bookshop-nosql:neo4j         # and look at the graph in http://localhost:7474
docker compose -f bookshop-nosql/compose.yaml down
```
