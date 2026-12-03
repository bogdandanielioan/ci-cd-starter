package mycode.onlinelibrary.user.librarian.exceptions;

public class LibrarianNotFoundException extends RuntimeException {

    public LibrarianNotFoundException(Long librarianId) {
        super("librarian with id " + librarianId + " not found");
    }

    public LibrarianNotFoundException(String email) {
        super("librarian with email " + email + " not found");
    }
}
