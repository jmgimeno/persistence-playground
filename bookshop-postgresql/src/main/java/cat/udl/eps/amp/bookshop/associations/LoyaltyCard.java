package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

/** 1:1 with {@link Customer}, owning side: it has the foreign key. */
@Entity
@Table(name = "loyalty_card")
public class LoyaltyCard {

    @Id @GeneratedValue
    private Long id;
    private int points;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")          // UNIQUE: that is what makes it 1:1
    private Customer customer;

    protected LoyaltyCard() {}
    public LoyaltyCard(Customer customer) { this.customer = customer; }

    public int getPoints() { return points; }
    public Customer getCustomer() { return customer; }
}
