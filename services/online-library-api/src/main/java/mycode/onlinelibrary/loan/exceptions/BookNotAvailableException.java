package mycode.onlinelibrary.loan.exceptions;

public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(Long bookId) {
        super("Book has no available copies with id=" + bookId);
    }
}
