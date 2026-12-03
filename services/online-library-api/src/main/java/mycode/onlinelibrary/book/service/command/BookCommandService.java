package mycode.onlinelibrary.book.service.command;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.dtos.BookUpdateRequest;

public interface BookCommandService {

    BookResponse createBook(BookCreateRequest req);
    BookResponse updateBook(Long bookId, BookUpdateRequest req);
    BookResponse deleteBook(Long bookId);
}
