package cat.udl.eps.amp.bookshop.associations;

import jakarta.persistence.*;

/** Does not know its book: the association goes only from Book to Review. */
@Entity
public class Review {

    @Id @GeneratedValue
    private Long id;
    private int stars;

    protected Review() {}
    public Review(int stars) { this.stars = stars; }

    public int getStars() { return stars; }
}
