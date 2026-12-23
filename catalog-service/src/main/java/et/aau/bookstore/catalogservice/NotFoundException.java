package et.aau.bookstore.catalogservice;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
