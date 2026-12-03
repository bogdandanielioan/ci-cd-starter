package mycode.onlinelibrary.integration;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.book.service.command.BookCommandService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookCommandServiceIT {

    @Autowired
    private BookCommandService bookCommandService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void createBook_persistsWithAllCopiesAvailable() {
        BookCreateRequest request = new BookCreateRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008, 4);

        BookResponse created = bookCommandService.createBook(request);

        assertEquals(4, created.availableCopies());
        assertTrue(bookRepository.findById((long) created.id()).isPresent());
    }
}
