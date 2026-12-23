package cat.udl.eps.amp.bookshop.nosql.mongodb;

import cat.udl.eps.amp.bookshop.nosql.mongodb.Order.Address;
import cat.udl.eps.amp.bookshop.nosql.mongodb.Order.Customer;
import cat.udl.eps.amp.bookshop.nosql.mongodb.Order.Line;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

class SampleOrders {

    private static final Line DUNE = new Line("111", "Dune", 1, new BigDecimal("12.00"));
    private static final Line EMMA = new Line("222", "Emma", 2, new BigDecimal("9.00"));
    private static final Customer ANNA = new Customer(7, "Anna");
    private static final Customer JOAN = new Customer(8, "Joan");
    private static final Address LLEIDA = new Address("Lleida", "25001");
    private static final Address GIRONA = new Address("Girona", "17001");

    static final List<Order> ALL = List.of(
            new Order(1001, ANNA, LocalDate.of(2026, 3, 2), List.of(DUNE, EMMA), LLEIDA, "paid"),
            new Order(1002, JOAN, LocalDate.of(2026, 3, 5), List.of(EMMA), GIRONA, "paid"),
            new Order(1003, ANNA, LocalDate.of(2026, 3, 9), List.of(DUNE), LLEIDA, "pending"));
}
