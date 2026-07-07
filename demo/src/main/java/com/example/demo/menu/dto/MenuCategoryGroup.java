package com.example.demo.menu.dto;

import java.util.List;

/**
 * Level 1 (카테고리/root) 메뉴 그룹.
 */
public record MenuCategoryGroup(
        Integer menuId,
        String menuKey,
        String menuName,
        List<RoleSubMenu> subMenus
) {
}
