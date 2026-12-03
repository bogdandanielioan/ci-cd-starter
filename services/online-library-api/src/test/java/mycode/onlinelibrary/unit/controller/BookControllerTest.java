package mycode.onlinelibrary.unit.controller;

import mycode.onlinelibrary.book.controller.BookController;
import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import mycode.onlinelibrary.book.dtos.BookResponse;
import mycode.onlinelibrary.book.service.command.BookCommandService;
import mycode.onlinelibrary.book.service.query.BookQueryService;
import mycode.onlinelibrary.config.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookCommandService bookCommandService;

    @Mock
    private BookQueryService bookQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new BookController(bookCommandService, bookQueryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createBook_returnsCreated() throws Exception {
        when(bookCommandService.createBook(any(BookCreateRequest.class)))
                .thenReturn(new BookResponse(1, "Clean Code", "Robert C. Martin", "9780132350884", 2008, 4, 4));

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Clean Code", "author": "Robert C. Martin", "isbn": "9780132350884", "publishedYear": 2008, "totalCopies": 4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.availableCopies").value(4));
    }

    @Test
    void createBook_withZeroCopies_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Clean Code", "author": "Robert C. Martin", "isbn": "9780132350884", "totalCopies": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
