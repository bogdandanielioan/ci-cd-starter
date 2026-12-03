package mycode.onlinelibrary.loan.mappers;

import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.model.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanResponse toDto(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getMember().getId(),
                loan.getBook().getId(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnedAt()
        );
    }
}
