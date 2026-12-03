package mycode.onlinelibrary.auth.service.impl;

import mycode.onlinelibrary.auth.dtos.AuthRequest;
import mycode.onlinelibrary.auth.dtos.AuthResponse;
import mycode.onlinelibrary.auth.dtos.RegisterRequest;
import mycode.onlinelibrary.auth.dtos.UserMeResponse;
import mycode.onlinelibrary.auth.service.AuthService;
import mycode.onlinelibrary.config.exceptions.InvalidRequestException;
import mycode.onlinelibrary.user.member.exceptions.MemberAlreadyExistsException;
import mycode.onlinelibrary.user.member.model.Member;
import mycode.onlinelibrary.user.model.Permission;
import mycode.onlinelibrary.user.model.PermissionTemplates;
import mycode.onlinelibrary.user.model.User;
import mycode.onlinelibrary.user.repository.UserRepository;
import mycode.onlinelibrary.config.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request == null) {
            throw new InvalidRequestException("request body must not be null");
        }

        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new MemberAlreadyExistsException(request.email());
        }

        User user = buildUser(request);
        user.setPermissions(PermissionTemplates.memberDefaults());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setActive(true);

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);
        return buildAuthResponse(savedUser, token);
    }

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        if (request == null) {
            throw new InvalidRequestException("request body must not be null");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = (User) authentication.getPrincipal();
        user.setLastLoginAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);
        return buildAuthResponse(savedUser, token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserMeResponse me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new InvalidRequestException("authenticated user not found");
        }
        return toMeResponse(user);
    }

    private User buildUser(RegisterRequest request) {
        return Member.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .build();
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                toMeResponse(user)
        );
    }

    private UserMeResponse toMeResponse(User user) {
        List<String> permissions = user.getPermissions().stream()
                .map(Permission::getAuthority)
                .sorted(Comparator.naturalOrder())
                .toList();

        return new UserMeResponse(
                (long) user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.isActive(),
                permissions
        );
    }
}
