package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

@Entity
public class Phone {

    @Id @GeneratedValue
    private Long id;
    private String number;

    protected Phone() {}
    public Phone(String number) { this.number = number; }

    public String getNumber() { return number; }
}
