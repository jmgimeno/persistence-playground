package cat.udl.eps.amp.bookshop.concurrency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/** The same book, well done: with a version, and with a hash code that never changes. */
@Entity
public class VersionedBook {

    @Id @GeneratedValue
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String isbn;                   // the natural key

    private int stock;

    @Version
    private int version;                   // JPA looks after it

    protected VersionedBook() {}
    public VersionedBook(String isbn, int stock) { this.isbn = isbn; this.stock = stock; }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public boolean equals(Object other) {
        return other instanceof VersionedBook book && isbn.equals(book.getIsbn());
    }

    @Override
    public int hashCode() { return isbn.hashCode(); }
}
