package mycode.onlinelibrary.loan.service.query.impl;

import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.exceptions.LoanNotFoundException;
import mycode.onlinelibrary.loan.mappers.LoanMapper;
import mycode.onlinelibrary.loan.model.Loan;
import mycode.onlinelibrary.loan.repository.LoanRepository;
import mycode.onlinelibrary.loan.service.query.LoanQueryService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class LoanQueryServiceImpl implements LoanQueryService {

    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;

    public LoanQueryServiceImpl(LoanRepository loanRepository, LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(loanMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .map(loanMapper::toDto)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> findByMemberId(Long memberId) {
        return loanRepository.findByMemberId(memberId).stream()
                .map(loanMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> findByBookId(Long bookId) {
        return loanRepository.findByBookId(bookId).stream()
                .map(loanMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> searchLoans(Long memberId, Long bookId, Boolean active) {
        List<Loan> loans;
        if (memberId != null && bookId != null) {
            loans = loanRepository.findByMemberIdAndBookId(memberId, bookId);
        } else if (memberId != null) {
            loans = loanRepository.findByMemberId(memberId);
        } else if (bookId != null) {
            loans = loanRepository.findByBookId(bookId);
        } else {
            loans = loanRepository.findAll();
        }

        return loans.stream()
                .filter(loan -> active == null || active == (loan.getReturnedAt() == null))
                .map(loanMapper::toDto)
                .toList();
    }
}
