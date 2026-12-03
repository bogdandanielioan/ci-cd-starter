package mycode.onlinelibrary.user.librarian.dtos;

public record LibrarianResponse(
        int id,
        String firstName,
        String lastName,
        String email,
        String employeeCode,
        String department,
        String jobTitle
) {
}
