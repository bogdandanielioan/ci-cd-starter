package mycode.onlinelibrary.user.permission.dtos;

import java.util.List;

public record UserPermissionsResponse(
        Long userId,
        List<String> permissions
) {
}
