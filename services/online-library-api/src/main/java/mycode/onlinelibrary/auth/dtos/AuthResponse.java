package mycode.onlinelibrary.auth.dtos;


public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresInSeconds,
        UserMeResponse user
) {
}
