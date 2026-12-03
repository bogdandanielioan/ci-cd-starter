package mycode.onlinelibrary.user.librarian.service.query;

import mycode.onlinelibrary.user.librarian.dtos.LibrarianResponse;

import java.util.List;

public interface LibrarianQueryService {

    List<LibrarianResponse> getAllLibrarians();

    LibrarianResponse getLibrarianById(Long librarianId);

    LibrarianResponse findByEmail(String email);

    List<LibrarianResponse> searchLibrarians(String query);
}
