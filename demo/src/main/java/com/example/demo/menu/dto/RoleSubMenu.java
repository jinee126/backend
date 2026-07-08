package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Level 2 (서브) 메뉴.
 * <ul>
 *     <li>자식(Level 3)이 있으면 3-depth 로, 액션은 {@code leafMenus} 에 채워지고 {@code actions} 는 비어있다.</li>
 *     <li>자식이 없으면 본인이 leaf 역할을 하여 {@code actions} 에 액션이 채워지고 {@code leafMenus} 는 비어있다.</li>
 * </ul>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleSubMenu {
    private Integer subMenuId;
    private String subMenuKey;
    private String subMenuName;
    private List<RoleLeafMenu> leafMenus;
    private String path;
    private List<ActionDetail> actions;
}
