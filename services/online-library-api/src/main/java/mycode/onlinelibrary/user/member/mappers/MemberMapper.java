package mycode.onlinelibrary.user.member.mappers;

import mycode.onlinelibrary.user.member.dtos.MemberCreateRequest;
import mycode.onlinelibrary.user.member.dtos.MemberResponse;
import mycode.onlinelibrary.user.member.model.Member;
import org.springframework.stereotype.Component;

@Component
public class MemberMapper {

    public Member toEntity(MemberCreateRequest req){
        if(req == null) return null;

        return Member.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .build();
    }

    public MemberResponse toDto(Member member){

        return new MemberResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail()
        );
    }
}
