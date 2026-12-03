package mycode.onlinelibrary.user.member.service.command;

import mycode.onlinelibrary.user.member.dtos.MemberCreateRequest;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;
import mycode.onlinelibrary.user.member.dtos.MemberUpdateRequest;

public interface MemberCommandService {

    MemberResponse createMember(MemberCreateRequest req);
    MemberResponse updateMember(Long memberId, MemberUpdateRequest req);
    MemberResponse deleteMember(Long memberId);
}
