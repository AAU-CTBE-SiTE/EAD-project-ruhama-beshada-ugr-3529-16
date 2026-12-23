package et.aau.bookstore.catalogservice;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BookServiceTest {
    private final BookRepository books = mock(BookRepository.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final BookService service = new BookService(books, categories);

    @Test
    void duplicateIsbnIsRejected() {
        when(books.existsByIsbn("123")).thenReturn(true);
        var request = new BookRequest("123", "Title", "Author", BigDecimal.TEN, 1, 1L);
        assertThrows(ConflictException.class, () -> service.create(request));
        verify(books, never()).save(any());
    }

    @Test
    void missingBookIsReported() {
        when(books.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.get(99L));
    }
}
