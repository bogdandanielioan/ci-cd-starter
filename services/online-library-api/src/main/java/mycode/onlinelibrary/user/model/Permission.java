package mycode.onlinelibrary.user.model;

public enum Permission {
    MEMBER_READ("member:read"),
    MEMBER_WRITE("member:write"),
    LIBRARIAN_READ("librarian:read"),
    LIBRARIAN_WRITE("librarian:write"),
    USER_READ("user:read"),
    USER_WRITE("user:write"),
    BOOK_READ("book:read"),
    BOOK_WRITE("book:write"),
    LOAN_READ("loan:read"),
    LOAN_WRITE("loan:write"),
    PROFILE_READ("profile:read"),
    PROFILE_WRITE("profile:write"),
    AUTH_READ("auth:read"),
    AUTH_WRITE("auth:write"),
    PASSWORD_READ("password:read"),
    PASSWORD_WRITE("password:write"),
    PERMISSION_READ("permission:read"),
    PERMISSION_WRITE("permission:write"),
    DASHBOARD_READ("dashboard:read"),
    DASHBOARD_WRITE("dashboard:write"),
    REPORT_READ("report:read"),
    REPORT_WRITE("report:write"),
    SETTINGS_READ("settings:read"),
    SETTINGS_WRITE("settings:write");

    private final String authority;

    Permission(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }
}
