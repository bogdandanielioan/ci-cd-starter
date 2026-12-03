package mycode.onlinelibrary.integration.http;

import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoanEndpointIT extends AbstractEndpointIntegrationTest {

    @Test
    void createLoan_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/loans")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"memberId": 1, "bookId": 1}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createLoan_asMember_returnsForbidden() throws Exception {
        var member = persistMember();
        var book = persistBook("9780132350884", 2);
        LoanCreateRequest request = new LoanCreateRequest((long) member.getId(), (long) book.getId(), null);

        mockMvc.perform(post("/loans")
                        .header("Authorization", bearerTokenFor(member))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createLoan_asLibrarian_decreasesAvailableCopies() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();
        var book = persistBook("9780132350884", 2);
        LoanCreateRequest request = new LoanCreateRequest((long) member.getId(), (long) book.getId(), null);

        mockMvc.perform(post("/loans")
                        .header("Authorization", bearerTokenFor(librarian))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.memberId").value(member.getId()))
                .andExpect(jsonPath("$.returnedAt").doesNotExist());

        assertEquals(1, bookRepository.findById((long) book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void createLoan_whenNoCopiesAvailable_returnsConflict() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();
        var book = persistBook("9780132350884", 1);
        persistActiveLoan(member, book);
        LoanCreateRequest request = new LoanCreateRequest((long) member.getId(), (long) book.getId(), null);

        mockMvc.perform(post("/loans")
                        .header("Authorization", bearerTokenFor(librarian))
                        .contentType(APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book has no available copies with id=" + book.getId()));
    }

    @Test
    void returnLoan_restoresCopyAndSecondReturnReturnsConflict() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();
        var book = persistBook("9780132350884", 1);
        var loan = persistActiveLoan(member, book);

        mockMvc.perform(put("/loans/{loanId}/return", loan.getId())
                        .header("Authorization", bearerTokenFor(librarian)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedAt").isNotEmpty());
        mockMvc.perform(patch("/loans/{loanId}/return", loan.getId())
                        .header("Authorization", bearerTokenFor(librarian)))
                .andExpect(status().isConflict());

        assertEquals(1, bookRepository.findById((long) book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void searchLoans_withActiveFilter_returnsOnlyActiveLoans() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();
        var book = persistBook("9780132350884", 2);
        var loan = persistActiveLoan(member, book);

        mockMvc.perform(get("/loans/search")
                        .header("Authorization", bearerTokenFor(librarian))
                        .param("memberId", String.valueOf(member.getId()))
                        .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(loan.getId()));
    }
}
