package cat.udl.eps.amp.bookshop.inheritance;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** One table per concrete class, with all its columns, the inherited ones too. */
public class TablePerClass {

    @Entity(name = "Item") @Table(name = "item")
    @Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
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

    @Entity(name = "Novel") @Table(name = "novel")
    public static class Novel extends Item {
        @Column(nullable = false)
        private Integer pages;

        protected Novel() {}
        public Novel(String title, BigDecimal price, int pages) { super(title, price); this.pages = pages; }

        public int getPages() { return pages; }
    }

    @Entity(name = "AudioBook") @Table(name = "audio_book")
    public static class AudioBook extends Item {
        @Column(nullable = false)
        private Integer minutes;

        protected AudioBook() {}
        public AudioBook(String title, BigDecimal price, int minutes) { super(title, price); this.minutes = minutes; }

        public int getMinutes() { return minutes; }
    }
}
