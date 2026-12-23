package cat.udl.eps.amp.bookshop.nosql.mongodb;

import com.mongodb.client.MongoClients;

public class Main {

    public static void main(String[] args) {
        try (var client = MongoClients.create("mongodb://localhost:27017")) {
            var database = client.getDatabase("bookshop");
            database.drop();                                   // always start from the same data
            var orders = new OrderRepository(database);
            SampleOrders.ALL.forEach(orders::add);

            System.out.println("Order 1001: " + orders.findById(1001).orElseThrow());
            orders.markAsPaid(1003);
            System.out.println("Paid orders to Lleida: " + orders.paidTo("Lleida").size());
            orders.copiesSold().forEach(System.out::println);
        }
    }
}
