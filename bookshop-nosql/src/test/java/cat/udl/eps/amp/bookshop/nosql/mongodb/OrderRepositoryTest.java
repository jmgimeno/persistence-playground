package cat.udl.eps.amp.bookshop.nosql.mongodb;

import cat.udl.eps.amp.bookshop.nosql.mongodb.OrderRepository.Sold;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class OrderRepositoryTest {

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:8");

    private MongoClient client;
    private MongoDatabase database;
    private OrderRepository orders;

    @BeforeEach
    void open() {
        client = MongoClients.create(mongo.getConnectionString());
        database = client.getDatabase("bookshop");
        database.drop();
        orders = new OrderRepository(database);
        SampleOrders.ALL.forEach(orders::add);
    }

    @AfterEach
    void close() { client.close(); }

    @Test
    void the_whole_aggregate_comes_back_in_one_read() {
        assertEquals(SampleOrders.ALL.getFirst(), orders.findById(1001).orElseThrow());
        assertTrue(orders.findById(1).isEmpty());
    }

    @Test
    void the_document_has_the_shape_of_the_record() {
        var document = database.getCollection("orders").find(eq("_id", 1001)).first();
        assertEquals("Lleida", document.get("shipTo", Document.class).getString("city"));
        assertEquals(2, document.getList("lines", Document.class).size());
    }

    @Test
    void the_id_is_unique() {
        assertThrows(MongoWriteException.class, () -> orders.add(SampleOrders.ALL.getFirst()));
    }

    @Test
    void finds_by_nested_fields_and_updates_one() {
        assertEquals(List.of(1001), orders.paidTo("Lleida").stream().map(Order::id).toList());
        assertTrue(orders.markAsPaid(1003));
        assertEquals(List.of(1001, 1003), orders.paidTo("Lleida").stream().map(Order::id).toList());
        assertFalse(orders.markAsPaid(1));
    }

    @Test
    void copies_sold() {
        assertEquals(List.of(new Sold("Emma", 4), new Sold("Dune", 1)), orders.copiesSold());
    }

    @Test
    void the_index_avoids_reading_the_whole_collection() {
        assertTrue(planOfOrdersOfCustomer7().contains("COLLSCAN"));
        orders.createIndexes();
        assertTrue(planOfOrdersOfCustomer7().contains("IXSCAN"));
    }

    private String planOfOrdersOfCustomer7() {
        return database.getCollection("orders").find(eq("customer.id", 7)).explain()
                .get("queryPlanner", Document.class).get("winningPlan").toString();
    }
}
