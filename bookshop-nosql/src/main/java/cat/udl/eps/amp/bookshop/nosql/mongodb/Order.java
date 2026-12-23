package cat.udl.eps.amp.bookshop.nosql.mongodb;

import org.bson.codecs.pojo.annotations.BsonId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** An aggregate: the order, with everything needed to show it. One order, one document. */
public record Order(@BsonId int id, Customer customer, LocalDate date,
                    List<Line> lines, Address shipTo, String status) {

    public record Customer(int id, String name) {}

    public record Line(String isbn, String title, int qty, BigDecimal price) {}

    public record Address(String city, String zip) {}
}
