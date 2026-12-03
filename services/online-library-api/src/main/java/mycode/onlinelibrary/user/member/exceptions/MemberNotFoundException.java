package mycode.onlinelibrary.user.member.exceptions;

public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(Long memberId) {
        super(memberId == null
                ? "Member not found"
                : "Member not found with id=" + memberId);
    }

    public MemberNotFoundException(String email) {
        super("Member not found with email=" + email);
    }
}
