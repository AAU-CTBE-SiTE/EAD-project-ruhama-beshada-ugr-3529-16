package et.aau.bookstore.catalogservice;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String isbn;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private BigDecimal price;

    private int stock;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;

    public void update(String isbn, String title, String author, BigDecimal price, int stock, Category category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public void reserve(int quantity) {
        if (stock < quantity) throw new ConflictException("Not enough stock for " + title);
        stock -= quantity;
    }
    public void release(int quantity) { stock += quantity; }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public Category getCategory() { return category; }
}

