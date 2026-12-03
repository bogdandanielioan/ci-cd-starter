package mycode.onlinelibrary.loan.service.query;

import mycode.onlinelibrary.loan.dtos.LoanResponse;

import java.util.List;

public interface LoanQueryService {

    List<LoanResponse> getAllLoans();
    LoanResponse getLoanById(Long loanId);
    List<LoanResponse> findByMemberId(Long memberId);
    List<LoanResponse> findByBookId(Long bookId);
    List<LoanResponse> searchLoans(Long memberId, Long bookId, Boolean active);
}
