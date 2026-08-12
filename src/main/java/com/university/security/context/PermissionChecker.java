package com.university.security.context;

/**
 * Checks whether the current user holds specific permissions.
 */
public class PermissionChecker {

    private PermissionChecker() {}

    public static boolean hasPermission(String permission) {
        CurrentUser user = SecurityContext.getCurrentUser();
        return user != null && user.hasPermission(permission);
    }

    public static boolean hasAllPermissions(String... permissions) {
        CurrentUser user = SecurityContext.getCurrentUser();
        if (user == null) return false;
        for (String perm : permissions) {
            if (!user.hasPermission(perm)) return false;
        }
        return true;
    }

    public static boolean hasAnyPermission(String... permissions) {
        CurrentUser user = SecurityContext.getCurrentUser();
        if (user == null) return false;
        for (String perm : permissions) {
            if (user.hasPermission(perm)) return true;
        }
        return false;
    }
}