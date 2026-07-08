package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Level 3 (리프) 메뉴. 실제 액션 권한이 이 레벨에 매핑된다. (Case A: 3-depth)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleLeafMenu {
    private Integer leafMenuId;
    private String leafMenuKey;
    private String leafMenuName;
    private String path;
    private List<ActionDetail> actions;
}
