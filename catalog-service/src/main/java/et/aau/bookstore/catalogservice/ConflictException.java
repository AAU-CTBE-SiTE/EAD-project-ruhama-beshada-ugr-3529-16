package et.aau.bookstore.catalogservice;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
