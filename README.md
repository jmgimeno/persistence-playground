# persistence-playground

One small bookshop, with three databases: how a Java program reads and writes its data in each of them.

| Subproject | Database | From Java |
| --- | --- | --- |
| `bookshop-postgresql` | PostgreSQL 19 | JDBC and JPA (Hibernate) |
| `bookshop-mongodb` | MongoDB 9 | the MongoDB driver |
| `bookshop-neo4j` | Neo4j 2026 | the Neo4j driver |

You need a JDK (21 or later) and Docker. The tests start their own databases, with Testcontainers:

```
./gradlew test                             # everything
./gradlew :bookshop-postgresql:test        # only one subproject
```

To run the programs, start the databases first (`compose.yaml`):

```
docker compose up -d --wait                # the three of them
docker compose up -d --wait postgresql     # or only one: postgresql, mongodb or neo4j
docker compose down -v                     # stop them, and forget the data
```

If port 5432 is already in use, you probably have another PostgreSQL running: stop it first.

## `bookshop-postgresql`

| Package | What to look at |
| --- | --- |
| `repository` | One interface, `BookRepository`, and two implementations: `JdbcBookRepository` and `JpaBookRepository`. SQL injection (`BookSearch`), a transaction (`Sales`) and the life cycle of an entity (`EntityLifeCycleTest`) |
| `associations` | 1:1, 1:N, N:1 and N:M, in one and in both directions; lazy loading and the N+1 problem (`AssociationsTest`) |
| `inheritance` | The same classes with the three strategies: single table, joined and table per class |
| `concurrency` | Two people change the same book: the lost update, and `@Version`; `equals` and `hashCode` of an entity (`ConcurrencyTest`) |
| `pool` | Why connections are reused, with HikariCP; what happens if nobody closes them (`PoolTest`) |
| `migrations` | How the tables change when they already have data, with Flyway: the files of `db/migration` (`MigrationsTest`) |

```
./gradlew :bookshop-postgresql:run --args=jdbc     # the repository with JDBC
./gradlew :bookshop-postgresql:run --args=jpa      # the same program with JPA, showing the SQL it sends
./gradlew :bookshop-postgresql:tables              # the tables that JPA creates from the classes, and the SQL of a polymorphic query
./gradlew :bookshop-postgresql:pool                # the time of a query, with and without the pool
./gradlew :bookshop-postgresql:migrate             # applies the migrations; run it twice
```

To look at the tables: `docker compose exec postgresql psql -U bookshop`, or any client, with user and password
`bookshop`. The `repository` example is in the schema `public`, and each of the others has its own (`associations`, `joined`…).

Two ways of using Testcontainers in the tests: one container shared by all of them, with a new database for each
test (`TestDatabase`), and one container for each class, with `@Testcontainers` and `@Container` (`BookGraphTest`,
in `bookshop-neo4j`).

## `bookshop-mongodb`

An order is one document: from records to documents, queries on nested fields, an update, an aggregation pipeline
and an index; old documents that do not fit the record (`ImplicitSchemaTest`).

```
./gradlew :bookshop-mongodb:run
```

## `bookshop-neo4j`

People, authors and books as a graph: Cypher with parameters, and a transaction.

```
./gradlew :bookshop-neo4j:run              # and look at the graph in http://localhost:7474
```
