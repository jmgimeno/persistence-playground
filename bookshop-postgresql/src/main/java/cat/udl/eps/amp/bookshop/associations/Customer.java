package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Customer {

    @Id @GeneratedValue
    private Long id;
    private String name;

    @Embedded
    private Address address;

    /** 1:1, inverse side. */
    @OneToOne(mappedBy = "customer")
    private LoyaltyCard card;

    /** 1:N with no more details: JPA creates a join table, customer_phone. */
    @OneToMany(cascade = CascadeType.ALL)
    private List<Phone> phones = new ArrayList<>();

    protected Customer() {}
    public Customer(String name, Address address) { this.name = name; this.address = address; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Address getAddress() { return address; }
    public LoyaltyCard getCard() { return card; }
    public List<Phone> getPhones() { return phones; }
}
