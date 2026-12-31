package cat.udl.eps.amp.bookshop.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A book. {@link JdbcBookRepository} ignores the annotations; {@link JpaBookRepository} lives on them.
 */
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                       // null: not in the database yet

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "published_on")
    private LocalDate publishedOn;

    @Column(nullable = false)
    private int stock;

    protected Book() {                     // required by JPA
    }

    public Book(String isbn, String title, BigDecimal price, LocalDate publishedOn, int stock) {
        this(null, isbn, title, price, publishedOn, stock);
    }

    Book(Long id, String isbn, String title, BigDecimal price, LocalDate publishedOn, int stock) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.price = price;
        this.publishedOn = publishedOn;
        this.stock = stock;
    }

    public Long getId() { return id; }
    void setId(Long id) { this.id = id; }

    public String getIsbn() { return isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDate getPublishedOn() { return publishedOn; }

    public int getStock() { return stock; }

    @Override
    public String toString() {
        return "Book[id=%s, isbn=%s, title=%s, price=%s, publishedOn=%s, stock=%d]"
                .formatted(id, isbn, title, price, publishedOn, stock);
    }
}
