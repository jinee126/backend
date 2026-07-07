package com.example.demo.menu.dto;

import java.util.List;

/**
 * Level 3 (리프) 메뉴. 실제 액션 권한이 이 레벨에 매핑된다. (Case A: 3-depth)
 */
public record RoleLeafMenu(
        Integer leafMenuId,
        String leafMenuKey,
        String leafMenuName,
        String path,
        List<ActionDetail> actions
) {
}
