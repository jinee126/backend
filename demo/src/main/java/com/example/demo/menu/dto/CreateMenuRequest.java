package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메뉴 생성 요청. id 는 서버가 채번(max+1)한다. 생성 시 고정 5종 권한이 자동 생성된다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMenuRequest {
    private String menuKey;
    private String menuName;
    private String path;
    private Integer parentId;
    private int displayOrder;
}
