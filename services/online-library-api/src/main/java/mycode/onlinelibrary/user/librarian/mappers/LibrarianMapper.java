package mycode.onlinelibrary.user.librarian.mappers;

import mycode.onlinelibrary.user.librarian.dtos.LibrarianResponse;
import mycode.onlinelibrary.user.librarian.model.Librarian;
import org.springframework.stereotype.Component;

@Component
public class LibrarianMapper {

    public LibrarianResponse toDto(Librarian librarian) {
        return new LibrarianResponse(
                librarian.getId(),
                librarian.getFirstName(),
                librarian.getLastName(),
                librarian.getEmail(),
                librarian.getEmployeeCode(),
                librarian.getDepartment(),
                librarian.getJobTitle()
        );
    }
}
