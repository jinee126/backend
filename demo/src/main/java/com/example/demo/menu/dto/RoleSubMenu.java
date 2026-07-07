package com.example.demo.menu.dto;

import java.util.List;

/**
 * Level 2 (서브) 메뉴.
 * <ul>
 *     <li>자식(Level 3)이 있으면 3-depth 로, 액션은 {@code leafMenus} 에 채워지고 {@code actions} 는 비어있다.</li>
 *     <li>자식이 없으면 본인이 leaf 역할을 하여 {@code actions} 에 액션이 채워지고 {@code leafMenus} 는 비어있다.</li>
 * </ul>
 */
public record RoleSubMenu(
        Integer subMenuId,
        String subMenuKey,
        String subMenuName,
        List<RoleLeafMenu> leafMenus,
        String path,
        List<ActionDetail> actions
) {
}
