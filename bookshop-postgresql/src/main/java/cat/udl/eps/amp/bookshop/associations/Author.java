package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/** N:M with {@link Book}, inverse side: it has no column and no table of its own. */
@Entity
public class Author {

    @Id @GeneratedValue
    private Long id;
    private String name;

    @ManyToMany(mappedBy = "authors")          // "look at Book.authors"
    private Set<Book> books = new HashSet<>();

    protected Author() {}
    public Author(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Set<Book> getBooks() { return books; }
}
