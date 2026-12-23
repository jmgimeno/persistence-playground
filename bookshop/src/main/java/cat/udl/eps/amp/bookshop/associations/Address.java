package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

/** Granularity: a class of its own, but its fields are columns of the customer table. */
@Embeddable
public record Address(String street, String city, String zip) {}
