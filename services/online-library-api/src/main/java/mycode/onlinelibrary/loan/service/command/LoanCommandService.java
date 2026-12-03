package mycode.onlinelibrary.loan.service.command;

import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;

public interface LoanCommandService {

    LoanResponse createLoan(LoanCreateRequest req);
    LoanResponse returnLoan(Long loanId);
}
