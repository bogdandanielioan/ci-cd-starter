package mycode.onlinelibrary.config.exceptions;

public class EmptySearchRequestException extends RuntimeException {
    public EmptySearchRequestException() {
        super("Search query must not be empty");
    }
}
