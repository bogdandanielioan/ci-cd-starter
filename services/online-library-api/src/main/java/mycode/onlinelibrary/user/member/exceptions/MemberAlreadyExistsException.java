package mycode.onlinelibrary.user.member.exceptions;

public class MemberAlreadyExistsException extends RuntimeException {
    public MemberAlreadyExistsException(String email) {
        super("Member already exists with email=" + email);
    }
}
