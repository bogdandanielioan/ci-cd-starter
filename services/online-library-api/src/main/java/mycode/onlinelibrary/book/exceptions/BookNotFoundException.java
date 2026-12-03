package mycode.onlinelibrary.book.exceptions;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(Long bookId) {
        super("Book not found with id=" + bookId);
    }

    public BookNotFoundException(String isbn) {
        super("Book not found with isbn=" + isbn);
    }
}
