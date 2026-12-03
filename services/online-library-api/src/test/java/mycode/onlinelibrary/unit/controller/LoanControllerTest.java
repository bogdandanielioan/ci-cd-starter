package mycode.onlinelibrary.unit.controller;

import mycode.onlinelibrary.config.GlobalExceptionHandler;
import mycode.onlinelibrary.loan.controller.LoanController;
import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.exceptions.BookNotAvailableException;
import mycode.onlinelibrary.loan.service.command.LoanCommandService;
import mycode.onlinelibrary.loan.service.query.LoanQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private LoanCommandService loanCommandService;

    @Mock
    private LoanQueryService loanQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new LoanController(loanCommandService, loanQueryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createLoan_whenBookUnavailable_returnsConflict() throws Exception {
        when(loanCommandService.createLoan(any(LoanCreateRequest.class))).thenThrow(new BookNotAvailableException(5L));

        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"memberId": 1, "bookId": 5}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book has no available copies with id=5"));
    }

    @Test
    void returnLoan_returnsReturnedLoan() throws Exception {
        LocalDate today = LocalDate.now();
        when(loanCommandService.returnLoan(3L)).thenReturn(new LoanResponse(3L, 1, 5, today, today.plusDays(14), today));

        mockMvc.perform(put("/loans/{loanId}/return", 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
    }
}
