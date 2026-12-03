package mycode.onlinelibrary.book.mappers;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.model.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(BookCreateRequest req) {
        if (req == null) return null;

        return Book.builder()
                .title(req.title())
                .author(req.author())
                .isbn(req.isbn())
                .publishedYear(req.publishedYear())
                .totalCopies(req.totalCopies())
                .availableCopies(req.totalCopies())
                .build();
    }

    public BookResponse toDto(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getPublishedYear(),
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }
}
