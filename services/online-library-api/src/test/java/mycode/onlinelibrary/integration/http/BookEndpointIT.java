package mycode.onlinelibrary.integration.http;

import mycode.onlinelibrary.book.dtos.BookCreateRequest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookEndpointIT extends AbstractEndpointIntegrationTest {

    @Test
    void getAllBooks_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAllBooks_asMember_returnsPersistedBooks() throws Exception {
        var member = persistMember();
        persistBook("9780132350884", 3);

        mockMvc.perform(get("/books")
                        .header("Authorization", bearerTokenFor(member)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.isbn == '9780132350884')].availableCopies").value(3));
    }

    @Test
    void createBook_asMember_returnsForbidden() throws Exception {
        var member = persistMember();
        BookCreateRequest request = new BookCreateRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008, 3);

        mockMvc.perform(post("/books")
                        .header("Authorization", bearerTokenFor(member))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBook_asLibrarian_returnsCreated() throws Exception {
        var librarian = persistLibrarian();
        BookCreateRequest request = new BookCreateRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008, 3);

        mockMvc.perform(post("/books")
                        .header("Authorization", bearerTokenFor(librarian))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.availableCopies").value(3));
    }

    @Test
    void createBook_withExistingIsbn_returnsConflict() throws Exception {
        var librarian = persistLibrarian();
        persistBook("9780132350884", 3);
        BookCreateRequest request = new BookCreateRequest("Other Title", "Other Author", "9780132350884", 2010, 1);

        mockMvc.perform(post("/books")
                        .header("Authorization", bearerTokenFor(librarian))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isConflict());
    }
}
