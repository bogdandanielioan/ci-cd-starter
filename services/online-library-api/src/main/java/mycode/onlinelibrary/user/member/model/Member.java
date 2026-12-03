package mycode.onlinelibrary.user.member.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import mycode.onlinelibrary.loan.model.Loan;
import mycode.onlinelibrary.user.model.User;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "member")
public class Member extends User {

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Loan> loans = new HashSet<>();

    @Column(name = "member_code", length = 50, unique = true)
    private String memberCode;

    @Column(name = "membership_date")
    private LocalDate membershipDate;

    @Column(name = "address", length = 200)
    private String address;
}
