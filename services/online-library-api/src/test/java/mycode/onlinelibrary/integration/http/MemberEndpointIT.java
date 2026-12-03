package mycode.onlinelibrary.integration.http;

import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemberEndpointIT extends AbstractEndpointIntegrationTest {

    @Test
    void createMember_asLibrarian_returnsCreated() throws Exception {
        var librarian = persistLibrarian();

        mockMvc.perform(post("/members")
                        .header("Authorization", bearerTokenFor(librarian))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"firstName": "Dana", "lastName": "Iorga", "email": "dana.iorga@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("dana.iorga@example.com"));
    }

    @Test
    void deleteMember_asMember_returnsForbidden() throws Exception {
        var member = persistMember();

        mockMvc.perform(delete("/members/{memberId}", member.getId())
                        .header("Authorization", bearerTokenFor(member)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getLoansForMember_returnsMemberLoans() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();
        var book = persistBook("9780132350884", 2);
        persistActiveLoan(member, book);

        mockMvc.perform(get("/members/{memberId}/loans", member.getId())
                        .header("Authorization", bearerTokenFor(librarian)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookId").value(book.getId()));
    }
}
