package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메뉴 수정 요청. menuKey 는 권한 키의 접두어이므로 변경 대상에서 제외한다. (구조/표시 속성만 수정)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMenuRequest {
    private String menuName;
    private String path;
    private Integer parentId;
    private int displayOrder;
    private boolean active;
}
