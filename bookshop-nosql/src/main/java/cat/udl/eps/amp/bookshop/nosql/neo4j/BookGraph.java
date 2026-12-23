package cat.udl.eps.amp.bookshop.nosql.neo4j;

import org.neo4j.driver.Driver;

import java.util.List;
import java.util.Map;

public class BookGraph {

    private final Driver driver;

    public BookGraph(Driver driver) {
        this.driver = driver;
    }

    public record Recommendation(String title, String author, String friend) {}

    /** Books of a category, by the authors that the friends of a person like. */
    public List<Recommendation> recommend(String person, String category) {
        String cypher = """
                MATCH (:Person {name: $person})-[:FRIEND]-(f:Person)
                      -[:LIKES]->(a:Author)-[:WROTE]->(b:Book)
                      -[:IN]->(:Category {name: $category})
                RETURN DISTINCT b.title AS title, a.name AS author, f.name AS friend
                ORDER BY title, friend
                """;
        return driver.executableQuery(cypher)
                .withParameters(Map.of("person", person, "category", category))
                .execute()
                .records().stream()
                .map(row -> new Recommendation(row.get("title").asString(),
                        row.get("author").asString(), row.get("friend").asString()))
                .toList();
    }

    /** People at most three friendships away. In SQL, this would be a recursive query. */
    public List<String> circleOf(String person) {
        String cypher = """
                MATCH (me:Person {name: $person})-[:FRIEND*1..3]-(p:Person)
                WHERE p <> me
                RETURN DISTINCT p.name AS name ORDER BY name
                """;
        return driver.executableQuery(cypher)
                .withParameters(Map.of("person", person))
                .execute()
                .records().stream().map(row -> row.get("name").asString()).toList();
    }

    /** Two statements in one transaction. The driver repeats the lambda if there is a transient failure. */
    public void replaceLike(String person, String oldAuthor, String newAuthor) {
        try (var session = driver.session()) {
            session.executeWriteWithoutResult(tx -> {
                tx.run("MATCH (:Person {name: $person})-[l:LIKES]->(:Author {name: $author}) DELETE l",
                        Map.of("person", person, "author", oldAuthor)).consume();
                var created = tx.run("""
                        MATCH (p:Person {name: $person}), (a:Author {name: $author})
                        MERGE (p)-[:LIKES]->(a)
                        RETURN a.name
                        """, Map.of("person", person, "author", newAuthor));
                if (!created.hasNext()) {
                    throw new IllegalArgumentException("unknown author: " + newAuthor);   // rollback
                }
            });
        }
    }

    /** Deletes everything, and creates a small graph. */
    public void createSample() {
        driver.executableQuery("MATCH (n) DETACH DELETE n").execute();
        driver.executableQuery("""
                CREATE (anna:Person {name: 'Anna'}), (joan:Person {name: 'Joan'}),
                       (pau:Person {name: 'Pau'}), (marta:Person {name: 'Marta'}), (nil:Person {name: 'Nil'}),
                       (anna)-[:FRIEND]->(joan), (joan)-[:FRIEND]->(pau),
                       (pau)-[:FRIEND]->(marta), (marta)-[:FRIEND]->(nil),
                       (db:Category {name: 'Databases'}), (sf:Category {name: 'Science fiction'}),
                       (kleppmann:Author {name: 'Martin Kleppmann'}), (herbert:Author {name: 'Frank Herbert'}),
                       (ddia:Book {title: 'Designing Data-Intensive Applications'}), (dune:Book {title: 'Dune'}),
                       (kleppmann)-[:WROTE]->(ddia), (ddia)-[:IN]->(db),
                       (herbert)-[:WROTE]->(dune), (dune)-[:IN]->(sf),
                       (joan)-[:LIKES]->(kleppmann), (joan)-[:LIKES]->(herbert), (pau)-[:LIKES]->(kleppmann)
                """).execute();
    }
}
