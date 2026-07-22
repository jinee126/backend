package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Role 생성 요청 바디.
 * <p>
 * Role 기본 정보(roleName, description)와 함께 최초 부여할 메뉴권한(permissionId) 목록을 넘긴다.
 * 서버는 Role 을 저장하고, 이 목록으로 role_menu_permission 매핑을 함께 생성한다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRoleRequest {
    private String roleName;
    private String description;
    private List<Long> grantedPermissionIds;
}
