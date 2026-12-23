package et.aau.bookstore.catalogservice;

import java.math.BigDecimal;

public record BookResponse(Long id, String isbn, String title, String author,
                           BigDecimal price, int stock, String category) {
    static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                b.getPrice(), b.getStock(), b.getCategory().getName());
    }
}
