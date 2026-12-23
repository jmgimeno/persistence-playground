package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

@Entity
@Table(name = "order_line")
public class OrderLine {

    @Id @GeneratedValue
    private Long id;
    private int quantity;

    /** Owning side of the association with Order: the foreign key is in this table. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    /** N:1 in one direction: a book does not know in which orders it is. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    protected OrderLine() {}
    OrderLine(Order order, Book book, int quantity) {
        this.order = order;
        this.book = book;
        this.quantity = quantity;
    }

    public int getQuantity() { return quantity; }
    public Order getOrder() { return order; }
    public Book getBook() { return book; }
}
