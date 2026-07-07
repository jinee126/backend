package com.example.demo.menu.service;

import java.util.UUID;

/**
 * 원본 Kotlin 의 {@code IllegalArgumentException("Role not found: $roleId")} 대응.
 */
public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException(UUID roleId) {
        super("Role not found: " + roleId);
    }

    public RoleNotFoundException(String roleName) {
        super("Role not found: " + roleName);
    }
}
