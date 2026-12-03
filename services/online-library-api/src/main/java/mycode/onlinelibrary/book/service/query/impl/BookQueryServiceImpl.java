package mycode.onlinelibrary.book.service.query.impl;

import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.exceptions.BookNotFoundException;
import mycode.onlinelibrary.book.mappers.BookMapper;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.book.service.query.BookQueryService;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class BookQueryServiceImpl implements BookQueryService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookQueryServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(bookMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .map(bookMapper::toDto)
                .orElseThrow(() -> new BookNotFoundException(bookId));
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponse findByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new InvalidRequestException("isbn must not be blank");
        }

        return bookRepository.findByIsbn(isbn.trim())
                .map(bookMapper::toDto)
                .orElseThrow(() -> new BookNotFoundException(isbn));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String query) {
        String normalized = query == null ? "" : query.trim();
        if (normalized.isEmpty()) {
            return List.of();
        }

        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCase(
                        normalized, normalized, normalized
                )
                .stream()
                .map(bookMapper::toDto)
                .toList();
    }
}
