package mycode.onlinelibrary.loan.exceptions;

public class LoanAlreadyReturnedException extends RuntimeException {
    public LoanAlreadyReturnedException(Long loanId) {
        super("Loan already returned with id=" + loanId);
    }
}
