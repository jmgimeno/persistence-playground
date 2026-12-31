package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")                        // ORDER is a reserved word in SQL
public class Order {

    @Id @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /** 1:N in both directions, inverse side. The lines live and die with their order. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() {}
    public Order(Customer customer) { this.customer = customer; }

    public void addLine(Book book, int quantity) {
        lines.add(new OrderLine(this, book, quantity));
    }

    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public List<OrderLine> getLines() { return lines; }
}
