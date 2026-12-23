package cat.udl.eps.amp.bookshop.nosql.neo4j;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.GraphDatabase;

public class Main {

    public static void main(String[] args) {
        try (var driver = GraphDatabase.driver("bolt://localhost:7687", AuthTokens.none())) {
            var graph = new BookGraph(driver);
            graph.createSample();
            System.out.println("For Anna: " + graph.recommend("Anna", "Databases"));
            System.out.println("Her circle: " + graph.circleOf("Anna"));
        }
    }
}
