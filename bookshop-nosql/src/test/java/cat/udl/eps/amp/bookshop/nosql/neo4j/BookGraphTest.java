package cat.udl.eps.amp.bookshop.nosql.neo4j;

import cat.udl.eps.amp.bookshop.nosql.neo4j.BookGraph.Recommendation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.neo4j.Neo4jContainer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class BookGraphTest {

    @Container
    static final Neo4jContainer neo4j = new Neo4jContainer("neo4j:5-community").withoutAuthentication();

    private static final String DDIA = "Designing Data-Intensive Applications";
    private static Driver driver;
    private BookGraph graph;

    @BeforeAll
    static void open() { driver = GraphDatabase.driver(neo4j.getBoltUrl(), AuthTokens.none()); }

    @AfterAll
    static void close() { driver.close(); }

    @BeforeEach
    void create() {
        graph = new BookGraph(driver);
        graph.createSample();
    }

    @Test
    void recommends_what_friends_like() {
        assertEquals(List.of(new Recommendation(DDIA, "Martin Kleppmann", "Joan")),
                graph.recommend("Anna", "Databases"));
    }

    @Test
    void up_to_three_steps_away() {
        assertEquals(List.of("Joan", "Marta", "Pau"), graph.circleOf("Anna"));    // Nil is at four
    }

    @Test
    void a_parameter_is_always_a_value() {
        assertEquals(List.of(), graph.circleOf("x'}) MATCH (p:Person) RETURN p.name //"));
    }

    @Test
    void both_statements_or_neither() {
        graph.replaceLike("Joan", "Martin Kleppmann", "Frank Herbert");
        assertEquals(List.of(), graph.recommend("Anna", "Databases"));

        assertThrows(IllegalArgumentException.class,
                () -> graph.replaceLike("Joan", "Frank Herbert", "Nobody"));
        assertEquals(List.of(new Recommendation("Dune", "Frank Herbert", "Joan")),
                graph.recommend("Anna", "Science fiction"));                      // the DELETE was undone
    }
}
