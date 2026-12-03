package mycode.onlinelibrary.loan.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record LoanCreateRequest(

        @NotNull
        Long memberId,

        @NotNull
        Long bookId,

        LocalDate dueDate
){}
