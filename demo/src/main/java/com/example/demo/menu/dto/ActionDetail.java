package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메뉴에 정의된 액션 단위 권한과, 현재 Role 에게 부여(granted)되었는지 여부.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActionDetail {
    private Long permissionId;
    private String permissionKey;
    private String action;
    private String description;
    private boolean granted;
}
