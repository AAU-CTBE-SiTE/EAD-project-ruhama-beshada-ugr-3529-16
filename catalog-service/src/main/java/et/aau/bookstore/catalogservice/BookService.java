package et.aau.bookstore.catalogservice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository books;
    private final CategoryRepository categories;

    public BookService(BookRepository books, CategoryRepository categories) {
        this.books = books;
        this.categories = categories;
    }

    public PageResponse<BookResponse> search(String q, Long categoryId, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("title"));
        Page<Book> result = categoryId == null
                ? books.findByTitleContainingIgnoreCase(q, pageable)
                : books.findByCategoryIdAndTitleContainingIgnoreCase(categoryId, q, pageable);
        return new PageResponse<>(result.getContent().stream().map(BookResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public BookResponse get(Long id) {
        return BookResponse.from(find(id));
    }

    @Transactional
    public BookResponse create(BookRequest r) {
        if (books.existsByIsbn(r.isbn())) {
            throw new ConflictException("A book with this ISBN already exists");
        }
        Book book = new Book();
        apply(book, r);
        return BookResponse.from(books.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest r) {
        Book book = find(id);
        apply(book, r);
        return BookResponse.from(book);
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book not found: " + id));
    }

    private void apply(Book book, BookRequest r) {
        Category category = categories.findById(r.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found: " + r.categoryId()));
        book.update(r.isbn(), r.title(), r.author(), r.price(), r.stock(), category);
    }
}
