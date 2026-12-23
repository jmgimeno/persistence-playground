package cat.udl.eps.amp.bookshop.nosql.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;

public class OrderRepository {

    private final MongoCollection<Order> orders;

    public OrderRepository(MongoDatabase database) {
        this.orders = database.getCollection("orders", Order.class);
    }

    public void add(Order order) {
        orders.insertOne(order);
    }

    public Optional<Order> findById(int id) {
        return Optional.ofNullable(orders.find(eq("_id", id)).first());
    }

    /** The dot reaches into the nested documents. */
    public List<Order> paidTo(String city) {
        return orders.find(and(eq("shipTo.city", city), eq("status", "paid")))
                .sort(Sorts.ascending("_id"))
                .into(new ArrayList<>());
    }

    /** Changes one field in the database, without reading the order. False if there is no such order. */
    public boolean markAsPaid(int id) {
        return orders.updateOne(eq("_id", id), Updates.set("status", "paid")).getMatchedCount() == 1;
    }

    public record Sold(String title, int copies) {}

    /** Copies sold of each title: a query that crosses the aggregates. */
    public List<Sold> copiesSold() {
        return orders.aggregate(List.of(
                Aggregates.match(eq("status", "paid")),
                Aggregates.unwind("$lines"),
                Aggregates.group("$lines.title", Accumulators.sum("copies", "$lines.qty")),
                Aggregates.project(new org.bson.Document("title", "$_id").append("copies", 1).append("_id", 0)),
                Aggregates.sort(Sorts.descending("copies"))
        ), Sold.class).into(new ArrayList<>());
    }

    public void createIndexes() {
        orders.createIndex(Indexes.ascending("customer.id"));
    }
}
