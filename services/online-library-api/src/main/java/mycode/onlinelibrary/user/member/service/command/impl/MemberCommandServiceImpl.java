package mycode.onlinelibrary.user.member.service.command.impl;

import mycode.onlinelibrary.user.member.dtos.MemberCreateRequest;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;
import mycode.onlinelibrary.user.member.dtos.MemberUpdateRequest;
import mycode.onlinelibrary.config.exceptions.EmptyUpdateRequestException;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.config.exceptions.RequestBodyMissingException;
import mycode.onlinelibrary.user.member.exceptions.MemberAlreadyExistsException;
import mycode.onlinelibrary.user.member.exceptions.MemberNotFoundException;
import mycode.onlinelibrary.user.member.mappers.MemberMapper;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.member.repository.MemberRepository;
import mycode.onlinelibrary.user.member.service.command.MemberCommandService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class MemberCommandServiceImpl implements MemberCommandService {
    private final MemberMapper memberMapper;
    private final MemberRepository memberRepository;

    public MemberCommandServiceImpl(MemberMapper memberMapper, MemberRepository memberRepository) {
        this.memberMapper = memberMapper;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional
    public MemberResponse createMember(MemberCreateRequest req) {
        if (req == null) {
            throw new RequestBodyMissingException();
        }

        if (req.email() == null || req.email().isBlank()) {
            throw new InvalidRequestException("email must not be blank");
        }

        if (memberRepository.existsByEmailJPQL(req.email().toLowerCase())) {
            throw new MemberAlreadyExistsException(req.email());
        }

        Member savedMember = memberRepository.save(memberMapper.toEntity(req));

        return memberMapper.toDto(savedMember);
    }

    @Override
    @Transactional
    public MemberResponse updateMember(Long memberId, MemberUpdateRequest req) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(()-> new MemberNotFoundException(memberId));

        if (req == null) {
            throw new RequestBodyMissingException();
        }
        if (req.firstName() == null && req.lastName() == null && req.email() == null) {
            throw new EmptyUpdateRequestException();
        }

        if (req.firstName() != null) {
            member.setFirstName(req.firstName());
        }
        if (req.lastName() != null) {
            member.setLastName(req.lastName());
        }
        if (req.email() != null) {
            member.setEmail(req.email());
        }

        return memberMapper.toDto(member);
    }

    @Override
    @Transactional
    public MemberResponse deleteMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(()-> new MemberNotFoundException(memberId));

        memberRepository.delete(member);

        return memberMapper.toDto(member);
    }


}
