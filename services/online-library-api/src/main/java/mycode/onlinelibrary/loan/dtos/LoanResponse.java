package mycode.onlinelibrary.loan.dtos;

import java.time.LocalDate;

public record LoanResponse(
        Long id,
        int memberId,
        int bookId,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnedAt
){}
