package com.university.security.context;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads and caches role → permissions mapping.
 * In a real deployment, load from DB and refresh via cache.
 */
public class RoleManager {

    // Simple in‑memory cache (replace with Redis / Ehcache for production)
    private static final Map<String, Set<String>> ROLE_PERMISSIONS = new ConcurrentHashMap<>();

    static {
        // Default mappings – in reality these come from `role_permissions` table
        ROLE_PERMISSIONS.put("ADMIN", Set.of(
                "USER_MANAGE", "STUDENT_CREATE", "STUDENT_UPDATE", "STUDENT_DELETE",
                "COURSE_CREATE", "COURSE_UPDATE", "COURSE_DELETE",
                "ENROLLMENT_MANAGE", "GRADE_CREATE", "GRADE_UPDATE",
                "REPORT_VIEW", "AUDIT_VIEW", "ANNOUNCEMENT_SEND"
        ));
        ROLE_PERMISSIONS.put("REGISTRAR", Set.of(
                "STUDENT_CREATE", "STUDENT_UPDATE", "STUDENT_VIEW",
                "ENROLLMENT_MANAGE", "GRADE_VIEW",
                "REPORT_VIEW", "TRANSCRIPT_GENERATE"
        ));
        ROLE_PERMISSIONS.put("INSTRUCTOR", Set.of(
                "COURSE_VIEW", "GRADE_CREATE", "GRADE_UPDATE",
                "ATTENDANCE_MARK", "ATTENDANCE_VIEW"
        ));
        ROLE_PERMISSIONS.put("STUDENT", Set.of(
                "STUDENT_VIEW_PROFILE", "GRADE_VIEW", "ATTENDANCE_VIEW", "COURSE_VIEW"
        ));
    }

    private RoleManager() {}

    public static Set<String> getPermissionsForRole(String role) {
        return ROLE_PERMISSIONS.getOrDefault(role.toUpperCase(), Set.of());
    }

    /** Call to reload from database (e.g., after admin changes permissions). */
    public static void reload(Map<String, Set<String>> freshMappings) {
        ROLE_PERMISSIONS.clear();
        ROLE_PERMISSIONS.putAll(freshMappings);
    }
}