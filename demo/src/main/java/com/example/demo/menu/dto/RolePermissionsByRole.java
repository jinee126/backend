package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 특정 Role 기준의 전체 메뉴 권한 트리 조회 결과.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionsByRole {
    private RoleResponse role;
    private List<MenuCategoryGroup> menus;
}
