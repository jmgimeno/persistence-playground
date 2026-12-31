package cat.udl.eps.amp.bookshop.concurrency;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.Objects;

/**
 * Two mistakes: it has no version, so a change can overwrite another one without notice;
 * and its hash code depends on the generated id, which changes when the book is saved.
 */
@Entity
public class PlainBook {

    @Id @GeneratedValue
    private Long id;
    private int stock;

    protected PlainBook() {}
    public PlainBook(int stock) { this.stock = stock; }

    public Long getId() { return id; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public boolean equals(Object other) {
        return other instanceof PlainBook book && Objects.equals(id, book.id);      // DON'T
    }

    @Override
    public int hashCode() { return Objects.hash(id); }                              // DON'T
}
