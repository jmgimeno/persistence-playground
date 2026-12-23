package cat.udl.eps.amp.bookshop.nosql.mongodb;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.codecs.configuration.CodecConfigurationException;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.unset;
import static org.junit.jupiter.api.Assertions.*;

/** The database accepts any document. What happens if it does not have the shape of the record? */
@Testcontainers(disabledWithoutDocker = true)
class ImplicitSchemaTest {

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:8");

    private MongoClient client;
    private MongoCollection<Document> documents;
    private OrderRepository orders;

    @BeforeEach
    void open() {
        client = MongoClients.create(mongo.getConnectionString());
        var database = client.getDatabase("bookshop");
        database.drop();
        documents = database.getCollection("orders");
        orders = new OrderRepository(database);
        orders.add(SampleOrders.ALL.getFirst());
    }

    @AfterEach
    void close() { client.close(); }

    private void change(Bson update) { documents.updateOne(eq("_id", 1001), update); }

    @Test
    void one_more_field_is_ignored() {
        change(set("gift", true));
        assertEquals(SampleOrders.ALL.getFirst(), orders.findById(1001).orElseThrow());
    }

    @Test
    void a_missing_field_is_null() {
        change(unset("shipTo"));
        assertNull(orders.findById(1001).orElseThrow().shipTo());
    }

    @Test
    void a_missing_field_of_a_primitive_type_is_an_error() {
        change(unset("customer.id"));
        assertThrows(RuntimeException.class, () -> orders.findById(1001));
    }

    @Test
    void another_type_is_an_error() {
        change(set("date", "yesterday"));
        assertThrows(CodecConfigurationException.class, () -> orders.findById(1001));
    }
}
