package mycode.onlinelibrary.user.librarian.service.query.impl;

import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.user.librarian.dtos.LibrarianResponse;
import mycode.onlinelibrary.user.librarian.exceptions.LibrarianNotFoundException;
import mycode.onlinelibrary.user.librarian.mappers.LibrarianMapper;
import mycode.onlinelibrary.user.librarian.repository.LibrarianRepository;
import mycode.onlinelibrary.user.librarian.service.query.LibrarianQueryService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class LibrarianQueryServiceImpl implements LibrarianQueryService {

    private final LibrarianRepository librarianRepository;
    private final LibrarianMapper librarianMapper;

    public LibrarianQueryServiceImpl(LibrarianRepository librarianRepository, LibrarianMapper librarianMapper) {
        this.librarianRepository = librarianRepository;
        this.librarianMapper = librarianMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibrarianResponse> getAllLibrarians() {
        return librarianRepository.findAll().stream()
                .map(librarianMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibrarianResponse getLibrarianById(Long librarianId) {
        return librarianRepository.findById(librarianId)
                .map(librarianMapper::toDto)
                .orElseThrow(() -> new LibrarianNotFoundException(librarianId));
    }

    @Override
    @Transactional(readOnly = true)
    public LibrarianResponse findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidRequestException("email must not be blank");
        }

        return librarianRepository.findByEmailIgnoreCase(email)
                .map(librarianMapper::toDto)
                .orElseThrow(() -> new LibrarianNotFoundException(email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibrarianResponse> searchLibrarians(String query) {
        String normalized = query == null ? "" : query.trim();
        if (normalized.isEmpty()) {
            return List.of();
        }

        return librarianRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        normalized,
                        normalized,
                        normalized
                )
                .stream()
                .map(librarianMapper::toDto)
                .toList();
    }
}
