package cat.udl.eps.amp.bookshop.inheritance;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** One table for the whole hierarchy, with a column that says the class of each row. */
public class SingleTable {

    @Entity(name = "Item") @Table(name = "item")
    @Inheritance(strategy = InheritanceType.SINGLE_TABLE)
    @DiscriminatorColumn(name = "kind")
    public static abstract class Item {
        @Id @GeneratedValue
        private Long id;
        @Column(nullable = false)
        private String title;
        private BigDecimal price;

        protected Item() {}
        Item(String title, BigDecimal price) { this.title = title; this.price = price; }

        public Long getId() { return id; }
        public String getTitle() { return title; }
        public BigDecimal getPrice() { return price; }
    }

    @Entity(name = "Novel") @DiscriminatorValue("NOVEL")
    public static class Novel extends Item {
        private Integer pages;                 // cannot be NOT NULL: an audiobook has no pages

        protected Novel() {}
        public Novel(String title, BigDecimal price, int pages) { super(title, price); this.pages = pages; }

        public int getPages() { return pages; }
    }

    @Entity(name = "AudioBook") @DiscriminatorValue("AUDIO")
    public static class AudioBook extends Item {
        private Integer minutes;

        protected AudioBook() {}
        public AudioBook(String title, BigDecimal price, int minutes) { super(title, price); this.minutes = minutes; }

        public int getMinutes() { return minutes; }
    }
}
