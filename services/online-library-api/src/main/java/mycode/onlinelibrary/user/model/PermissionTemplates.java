package mycode.onlinelibrary.user.model;

import java.util.EnumSet;
import java.util.Set;

public final class PermissionTemplates {

    private static final Set<Permission> MEMBER_DEFAULTS = EnumSet.of(
            Permission.MEMBER_READ,
            Permission.BOOK_READ,
            Permission.LOAN_READ,
            Permission.PROFILE_READ,
            Permission.PROFILE_WRITE,
            Permission.AUTH_READ,
            Permission.AUTH_WRITE,
            Permission.PASSWORD_READ,
            Permission.PASSWORD_WRITE,
            Permission.DASHBOARD_READ
    );

    private static final Set<Permission> LIBRARIAN_DEFAULTS = EnumSet.of(
            Permission.MEMBER_READ,
            Permission.MEMBER_WRITE,
            Permission.LIBRARIAN_READ,
            Permission.BOOK_READ,
            Permission.BOOK_WRITE,
            Permission.LOAN_READ,
            Permission.LOAN_WRITE,
            Permission.PROFILE_READ,
            Permission.PROFILE_WRITE,
            Permission.AUTH_READ,
            Permission.AUTH_WRITE,
            Permission.PASSWORD_READ,
            Permission.PASSWORD_WRITE,
            Permission.DASHBOARD_READ,
            Permission.DASHBOARD_WRITE,
            Permission.REPORT_READ
    );

    private PermissionTemplates() {
    }

    public static Set<Permission> memberDefaults() {
        return EnumSet.copyOf(MEMBER_DEFAULTS);
    }

    public static Set<Permission> librarianDefaults() {
        return EnumSet.copyOf(LIBRARIAN_DEFAULTS);
    }

    public static Set<Permission> headLibrarianDefaults() {
        return EnumSet.allOf(Permission.class);
    }
}
