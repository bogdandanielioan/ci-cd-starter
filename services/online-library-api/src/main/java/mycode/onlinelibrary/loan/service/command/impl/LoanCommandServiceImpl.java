package mycode.onlinelibrary.loan.service.command.impl;

import mycode.onlinelibrary.book.exceptions.BookNotFoundException;
import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.config.exceptions.RequestBodyMissingException;
import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.exceptions.BookNotAvailableException;
import mycode.onlinelibrary.loan.exceptions.LoanAlreadyReturnedException;
import mycode.onlinelibrary.loan.exceptions.LoanNotFoundException;
import mycode.onlinelibrary.loan.mappers.LoanMapper;
import mycode.onlinelibrary.loan.model.Loan;
import mycode.onlinelibrary.loan.repository.LoanRepository;
import mycode.onlinelibrary.loan.service.command.LoanCommandService;
import mycode.onlinelibrary.user.member.exceptions.MemberNotFoundException;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class LoanCommandServiceImpl implements LoanCommandService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final LoanMapper loanMapper;

    public LoanCommandServiceImpl(
            LoanRepository loanRepository,
            MemberRepository memberRepository,
            BookRepository bookRepository,
            LoanMapper loanMapper
    ) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    @Transactional
    public LoanResponse createLoan(LoanCreateRequest req) {
        if (req == null) {
            throw new RequestBodyMissingException();
        }

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = req.dueDate() != null ? req.dueDate() : loanDate.plusDays(DEFAULT_LOAN_DAYS);
        if (dueDate.isBefore(loanDate)) {
            throw new InvalidRequestException("dueDate must not be before today");
        }

        Member member = memberRepository.findById(req.memberId())
                .orElseThrow(() -> new MemberNotFoundException(req.memberId()));
        Book book = bookRepository.findByIdForUpdate(req.bookId())
                .orElseThrow(() -> new BookNotFoundException(req.bookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new BookNotAvailableException(req.bookId());
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        Loan loan = Loan.builder()
                .member(member)
                .book(book)
                .loanDate(loanDate)
                .dueDate(dueDate)
                .build();
        return loanMapper.toDto(loanRepository.save(loan));
    }

    @Override
    @Transactional
    public LoanResponse returnLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getReturnedAt() != null) {
            throw new LoanAlreadyReturnedException(loanId);
        }

        Book book = bookRepository.findByIdForUpdate((long) loan.getBook().getId())
                .orElseThrow(() -> new BookNotFoundException((long) loan.getBook().getId()));
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        loan.setReturnedAt(LocalDate.now());

        return loanMapper.toDto(loan);
    }
}
