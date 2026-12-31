package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Book {

    @Id @GeneratedValue
    private Long id;
    private String title;

    /** N:M, owning side: the join table book_author holds the pairs. */
    @ManyToMany
    @JoinTable(name = "book_author",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    private Set<Author> authors = new HashSet<>();

    /** 1:N in one direction, with a column in the other table: review.book_id. */
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "book_id")
    private List<Review> reviews = new ArrayList<>();

    protected Book() {}
    public Book(String title) { this.title = title; }

    /** Keeps the two sides of the association in step. */
    public void addAuthor(Author author) {
        authors.add(author);
        author.getBooks().add(this);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Set<Author> getAuthors() { return authors; }
    public List<Review> getReviews() { return reviews; }
}
