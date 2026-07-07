package com.example.demo.menu.dto;

import java.util.UUID;

/**
 * Role 요약 정보.
 */
public record RoleSummary(
        UUID id,
        String roleName,
        String description,
        long userCount
) {
}
