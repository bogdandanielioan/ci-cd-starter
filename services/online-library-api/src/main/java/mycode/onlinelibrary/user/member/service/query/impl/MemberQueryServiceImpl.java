package mycode.onlinelibrary.user.member.service.query.impl;

import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.loan.mappers.LoanMapper;
import mycode.onlinelibrary.loan.repository.LoanRepository;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;
import mycode.onlinelibrary.user.member.exceptions.MemberNotFoundException;
import mycode.onlinelibrary.user.member.mappers.MemberMapper;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import mycode.onlinelibrary.user.member.service.query.MemberQueryService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class MemberQueryServiceImpl implements MemberQueryService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;

    public MemberQueryServiceImpl(
            MemberRepository memberRepository,
            MemberMapper memberMapper,
            LoanRepository loanRepository,
            LoanMapper loanMapper
    ) {
        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(memberMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long memberId) {
        return memberRepository.findById(memberId)
                .map(memberMapper::toDto)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponse findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidRequestException("email must not be blank");
        }

        return memberRepository.findByEmailIgnoreCase(email)
                .map(memberMapper::toDto)
                .orElseThrow(() -> new MemberNotFoundException(email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> searchMembers(String query) {
        String normalized = query == null ? "" : query.trim();
        if (normalized.isEmpty()) {
            return List.of();
        }

        return memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        normalized, normalized, normalized
                )
                .stream()
                .map(memberMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponse> getLoansForMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }

        return loanRepository.findByMemberId(memberId).stream()
                .map(loanMapper::toDto)
                .toList();
    }
}
