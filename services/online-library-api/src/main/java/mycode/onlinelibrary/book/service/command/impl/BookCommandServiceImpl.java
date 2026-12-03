package mycode.onlinelibrary.book.service.command.impl;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.dtos.BookUpdateRequest;
import mycode.onlinelibrary.book.exceptions.BookAlreadyExistsException;
import mycode.onlinelibrary.book.exceptions.BookNotFoundException;
import mycode.onlinelibrary.book.mappers.BookMapper;
import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.book.service.command.BookCommandService;
import mycode.onlinelibrary.config.exceptions.EmptyUpdateRequestException;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.config.exceptions.RequestBodyMissingException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BookCommandServiceImpl implements BookCommandService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookCommandServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional
    public BookResponse createBook(BookCreateRequest req) {
        if (req == null) {
            throw new RequestBodyMissingException();
        }
        if (bookRepository.existsByIsbn(req.isbn())) {
            throw new BookAlreadyExistsException(req.isbn());
        }

        Book saved = bookRepository.save(bookMapper.toEntity(req));
        return bookMapper.toDto(saved);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long bookId, BookUpdateRequest req) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (req == null) {
            throw new RequestBodyMissingException();
        }
        if (req.title() == null && req.author() == null && req.isbn() == null
                && req.publishedYear() == null && req.totalCopies() == null) {
            throw new EmptyUpdateRequestException();
        }

        if (req.title() != null) {
            book.setTitle(req.title());
        }
        if (req.author() != null) {
            book.setAuthor(req.author());
        }
        if (req.isbn() != null && !req.isbn().equals(book.getIsbn())) {
            if (bookRepository.existsByIsbn(req.isbn())) {
                throw new BookAlreadyExistsException(req.isbn());
            }
            book.setIsbn(req.isbn());
        }
        if (req.publishedYear() != null) {
            book.setPublishedYear(req.publishedYear());
        }
        if (req.totalCopies() != null) {
            int borrowed = book.getTotalCopies() - book.getAvailableCopies();
            if (req.totalCopies() < borrowed) {
                throw new InvalidRequestException("totalCopies must not be lower than the copies currently on loan");
            }
            book.setTotalCopies(req.totalCopies());
            book.setAvailableCopies(req.totalCopies() - borrowed);
        }

        return bookMapper.toDto(book);
    }

    @Override
    @Transactional
    public BookResponse deleteBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        bookRepository.delete(book);
        return bookMapper.toDto(book);
    }
}
