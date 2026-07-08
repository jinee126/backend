package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Level 1 (카테고리/root) 메뉴 그룹.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategoryGroup {
    private Integer menuId;
    private String menuKey;
    private String menuName;
    private List<RoleSubMenu> subMenus;
}
