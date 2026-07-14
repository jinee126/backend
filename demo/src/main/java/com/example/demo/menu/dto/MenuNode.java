package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 메뉴 구성(구조) 관리 화면용 트리 노드. (권한/Role 정보 없이 메뉴 구조만 표현)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuNode {
    private Integer id;
    private String menuKey;
    private String menuName;
    private String path;
    private Integer parentId;
    private int displayOrder;
    private boolean active;
    private List<MenuNode> children;
}
