package mycode.onlinelibrary.user.librarian.controller;

import mycode.onlinelibrary.user.librarian.dtos.LibrarianResponse;
import mycode.onlinelibrary.user.librarian.service.query.LibrarianQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/librarians")
@Tag(name = "Librarians", description = "Librarian query endpoints. Read operations require librarian:read.")
public class LibrarianController {

    private final LibrarianQueryService librarianQueryService;

    public LibrarianController(LibrarianQueryService librarianQueryService) {
        this.librarianQueryService = librarianQueryService;
    }

    @GetMapping
    @Operation(summary = "Get all librarians", description = "Required permission: librarian:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LibrarianResponse> getAllLibrarians() {
        return librarianQueryService.getAllLibrarians();
    }

    @GetMapping("/{librarianId}")
    @Operation(summary = "Get librarian by id", description = "Required permission: librarian:read", security = @SecurityRequirement(name = "bearerAuth"))
    public LibrarianResponse getLibrarianById(@PathVariable @Positive Long librarianId) {
        return librarianQueryService.getLibrarianById(librarianId);
    }

    @GetMapping("/find-by-email")
    @Operation(summary = "Find librarian by email", description = "Required permission: librarian:read", security = @SecurityRequirement(name = "bearerAuth"))
    public LibrarianResponse findByEmail(@RequestParam @NotBlank String email) {
        return librarianQueryService.findByEmail(email);
    }

    @GetMapping("/search")
    @Operation(summary = "Search librarians", description = "Required permission: librarian:read", security = @SecurityRequirement(name = "bearerAuth"))
    public List<LibrarianResponse> searchLibrarians(@RequestParam(name = "q", required = false) String query) {
        return librarianQueryService.searchLibrarians(query);
    }
}
