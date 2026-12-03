package mycode.onlinelibrary.loan.repository;

import mycode.onlinelibrary.loan.model.Loan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Override
    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findAll();

    @Override
    @EntityGraph(attributePaths = {"member", "book"})
    Optional<Loan> findById(Long loanId);

    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findByMemberId(Long memberId);

    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findByBookId(Long bookId);

    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findByMemberIdAndBookId(Long memberId, Long bookId);

    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findByReturnedAtIsNull();
}
