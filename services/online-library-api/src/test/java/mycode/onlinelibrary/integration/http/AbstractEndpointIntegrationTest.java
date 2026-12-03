package mycode.onlinelibrary.integration.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import mycode.onlinelibrary.book.model.Book;
import mycode.onlinelibrary.book.repository.BookRepository;
import mycode.onlinelibrary.config.security.JwtService;
import mycode.onlinelibrary.loan.model.Loan;
import mycode.onlinelibrary.loan.repository.LoanRepository;
import mycode.onlinelibrary.user.librarian.model.Librarian;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import mycode.onlinelibrary.user.model.Permission;
import mycode.onlinelibrary.user.model.PermissionTemplates;
import mycode.onlinelibrary.user.model.User;
import mycode.onlinelibrary.user.repository.UserRepository;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
abstract class AbstractEndpointIntegrationTest {

    protected static final String DEFAULT_PASSWORD = "password123";

    private final AtomicInteger sequence = new AtomicInteger();

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected MemberRepository memberRepository;

    @Autowired
    protected BookRepository bookRepository;

    @Autowired
    protected LoanRepository loanRepository;

    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    protected String bearerTokenFor(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    protected Librarian persistLibrarian() {
        return persistLibrarian(PermissionTemplates.librarianDefaults());
    }

    protected Librarian persistHeadLibrarian() {
        return persistLibrarian(PermissionTemplates.headLibrarianDefaults());
    }

    protected Member persistMember() {
        String marker = nextMarker("member");
        Member member = Member.builder()
                .firstName("Member" + marker)
                .lastName("User" + marker)
                .email("member-" + marker + "@example.com")
                .phoneNumber("+4000002" + marker)
                .permissions(PermissionTemplates.memberDefaults())
                .passwordHash(passwordEncoder.encode(DEFAULT_PASSWORD))
                .active(true)
                .build();
        return memberRepository.saveAndFlush(member);
    }

    protected Book persistBook(String isbn, int copies) {
        Book book = Book.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn(isbn)
                .publishedYear(2008)
                .totalCopies(copies)
                .availableCopies(copies)
                .build();
        return bookRepository.saveAndFlush(book);
    }

    protected Loan persistActiveLoan(Member member, Book book) {
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(book);
        Loan loan = Loan.builder()
                .member(member)
                .book(book)
                .loanDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .build();
        return loanRepository.saveAndFlush(loan);
    }

    private Librarian persistLibrarian(Set<Permission> permissions) {
        String marker = nextMarker("librarian");
        Librarian librarian = Librarian.builder()
                .firstName("Librarian" + marker)
                .lastName("User" + marker)
                .email("librarian-" + marker + "@example.com")
                .phoneNumber("+4000001" + marker)
                .employeeCode("LIB-" + marker)
                .department("Circulation")
                .jobTitle("Librarian")
                .permissions(permissions)
                .passwordHash(passwordEncoder.encode(DEFAULT_PASSWORD))
                .active(true)
                .build();
        userRepository.saveAndFlush(librarian);
        return librarian;
    }

    private String nextMarker(String prefix) {
        return prefix + "-" + sequence.incrementAndGet();
    }
}
