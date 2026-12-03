package mycode.onlinelibrary.integration;

import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.loan.dtos.LoanCreateRequest;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.exceptions.LoanAlreadyReturnedException;
import mycode.onlinelibrary.loan.service.command.LoanCommandService;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoanCommandServiceIT {

    @Autowired
    private LoanCommandService loanCommandService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void createLoan_decreasesAvailableCopies() {
        Member member = persistMember("dana.iorga@test.com");
        Book book = persistBook("9780132350884", 2);

        LoanResponse loan = loanCommandService.createLoan(new LoanCreateRequest((long) member.getId(), (long) book.getId(), null));

        assertNotNull(loan.id());
        assertEquals(1, bookRepository.findById((long) book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void returnLoan_restoresCopyAndRejectsSecondReturn() {
        Member member = persistMember("dana.iorga@test.com");
        Book book = persistBook("9780132350884", 1);
        LoanResponse loan = loanCommandService.createLoan(new LoanCreateRequest((long) member.getId(), (long) book.getId(), null));

        loanCommandService.returnLoan(loan.id());

        assertEquals(1, bookRepository.findById((long) book.getId()).orElseThrow().getAvailableCopies());
        assertThrows(LoanAlreadyReturnedException.class, () -> loanCommandService.returnLoan(loan.id()));
    }

    private Member persistMember(String email) {
        return memberRepository.save(Member.builder()
                .firstName("Dana")
                .lastName("Iorga")
                .email(email)
                .build());
    }

    private Book persistBook(String isbn, int copies) {
        return bookRepository.save(Book.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn(isbn)
                .totalCopies(copies)
                .availableCopies(copies)
                .build());
    }
}
