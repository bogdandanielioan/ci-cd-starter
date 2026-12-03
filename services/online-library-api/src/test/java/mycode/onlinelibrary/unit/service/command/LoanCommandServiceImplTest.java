package mycode.onlinelibrary.unit.service.command;

import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.exceptions.BookNotAvailableException;
import mycode.onlinelibrary.loan.exceptions.LoanAlreadyReturnedException;
import mycode.onlinelibrary.loan.mappers.LoanMapper;
import mycode.onlinelibrary.loan.model.Loan;
import mycode.onlinelibrary.loan.repository.LoanRepository;
import mycode.onlinelibrary.loan.service.command.impl.LoanCommandServiceImpl;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanCommandServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private BookRepository bookRepository;

    private LoanCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new LoanCommandServiceImpl(loanRepository, memberRepository, bookRepository, new LoanMapper());
    }

    @Test
    void createLoan_decreasesAvailableCopies() {
        Member member = Member.builder().id(1).build();
        Book book = Book.builder().id(2).totalCopies(3).availableCopies(3).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = service.createLoan(new LoanCreateRequest(1L, 2L, null));

        assertEquals(2, book.getAvailableCopies());
        assertEquals(LocalDate.now().plusDays(14), response.dueDate());
    }

    @Test
    void createLoan_whenNoCopiesLeft_throwsAndDoesNotSave() {
        Member member = Member.builder().id(1).build();
        Book book = Book.builder().id(2).totalCopies(1).availableCopies(0).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book));

        assertThrows(BookNotAvailableException.class, () -> service.createLoan(new LoanCreateRequest(1L, 2L, null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnLoan_increasesAvailableCopiesAndSetsReturnedAt() {
        Member member = Member.builder().id(1).build();
        Book book = Book.builder().id(2).totalCopies(3).availableCopies(2).build();
        Loan loan = Loan.builder().id(7L).member(member).book(book)
                .loanDate(LocalDate.now().minusDays(3)).dueDate(LocalDate.now().plusDays(11)).build();
        when(loanRepository.findById(7L)).thenReturn(Optional.of(loan));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book));

        LoanResponse response = service.returnLoan(7L);

        assertEquals(3, book.getAvailableCopies());
        assertNotNull(response.returnedAt());
    }

    @Test
    void returnLoan_whenAlreadyReturned_throws() {
        Loan loan = Loan.builder().id(7L).returnedAt(LocalDate.now()).build();
        when(loanRepository.findById(7L)).thenReturn(Optional.of(loan));

        assertThrows(LoanAlreadyReturnedException.class, () -> service.returnLoan(7L));
    }
}
