package mycode.onlinelibrary.book.exceptions;

public class BookAlreadyExistsException extends RuntimeException {
    public BookAlreadyExistsException(String isbn) {
        super("Book already exists with isbn=" + isbn);
    }
}
