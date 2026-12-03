package mycode.onlinelibrary.book.service.query;

import mycode.onlinelibrary.book.dtos.BookResponse;

import java.util.List;

public interface BookQueryService {

    List<BookResponse> getAllBooks();
    BookResponse getBookById(Long bookId);
    BookResponse findByIsbn(String isbn);
    List<BookResponse> searchBooks(String query);
}
