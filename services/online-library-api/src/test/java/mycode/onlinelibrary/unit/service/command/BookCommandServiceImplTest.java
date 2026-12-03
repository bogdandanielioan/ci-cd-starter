package mycode.onlinelibrary.unit.service.command;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.dtos.BookUpdateRequest;
import mycode.onlinelibrary.book.exceptions.BookAlreadyExistsException;
import mycode.onlinelibrary.book.mappers.BookMapper;
import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.book.service.command.impl.BookCommandServiceImpl;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookCommandServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    private BookCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BookCommandServiceImpl(bookRepository, new BookMapper());
    }

    @Test
    void createBook_setsAvailableCopiesToTotal() {
        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = service.createBook(
                new BookCreateRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008, 4));

        assertEquals(4, response.totalCopies());
        assertEquals(4, response.availableCopies());
    }

    @Test
    void createBook_whenIsbnExists_throwsAndDoesNotSave() {
        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThrows(BookAlreadyExistsException.class, () -> service.createBook(
                new BookCreateRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008, 4)));

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void updateBook_whenTotalBelowBorrowed_throws() {
        Book book = Book.builder().id(1).title("Clean Code").author("Robert C. Martin")
                .isbn("9780132350884").totalCopies(4).availableCopies(1).build();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(InvalidRequestException.class, () -> service.updateBook(1L,
                new BookUpdateRequest(null, null, null, null, 2)));
    }
}
