package com.example.demo.menu.dto;

/**
 * 메뉴에 정의된 액션 단위 권한과, 현재 Role 에게 부여(granted)되었는지 여부.
 */
public record ActionDetail(
        Long permissionId,
        String permissionKey,
        String action,
        String description,
        boolean granted
) {
}
