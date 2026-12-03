package mycode.onlinelibrary.user.member.service.query;

import mycode.onlinelibrary.loan.dtos.LoanResponse;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;

import java.util.List;

public interface MemberQueryService {

    List<MemberResponse> getAllMembers();
    MemberResponse getMemberById(Long memberId);
    MemberResponse findByEmail(String email);
    List<MemberResponse> searchMembers(String query);
    List<LoanResponse> getLoansForMember(Long memberId);
}
