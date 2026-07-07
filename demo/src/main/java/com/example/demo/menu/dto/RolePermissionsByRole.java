package com.example.demo.menu.dto;

import java.util.List;

/**
 * 특정 Role 기준의 전체 메뉴 권한 트리 조회 결과.
 */
public record RolePermissionsByRole(
        RoleSummary role,
        List<MenuCategoryGroup> menus
) {
}
