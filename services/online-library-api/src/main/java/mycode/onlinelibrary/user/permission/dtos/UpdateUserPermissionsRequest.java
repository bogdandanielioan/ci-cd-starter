package mycode.onlinelibrary.user.permission.dtos;

import mycode.onlinelibrary.user.model.Permission;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record UpdateUserPermissionsRequest(
        @NotEmpty Set<Permission> permissions
) {
}
