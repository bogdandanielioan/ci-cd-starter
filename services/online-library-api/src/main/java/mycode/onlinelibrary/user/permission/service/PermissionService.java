package mycode.onlinelibrary.user.permission.service;

import mycode.onlinelibrary.user.model.Permission;
import mycode.onlinelibrary.user.permission.dtos.PermissionResponse;
import mycode.onlinelibrary.user.permission.dtos.UserPermissionsResponse;

import java.util.List;
import java.util.Set;

public interface PermissionService {

    List<PermissionResponse> getAllPermissions();

    UserPermissionsResponse getUserPermissions(Long userId);

    UserPermissionsResponse addPermissions(Long userId, Set<Permission> permissions);

    UserPermissionsResponse removePermission(Long userId, Permission permission);
}
