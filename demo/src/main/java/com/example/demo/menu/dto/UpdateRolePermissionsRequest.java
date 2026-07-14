package com.example.demo.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Role 에게 부여할 권한(permissionId) 집합을 통째로 교체하는 요청 바디.
 * <p>
 * 프론트엔드(메뉴 관리 화면)에서 체크된 액션들의 permissionId 목록을 넘긴다.
 * 서버는 해당 Role 의 기존 매핑을 모두 지우고 이 목록으로 다시 채운다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRolePermissionsRequest {
    private List<Long> grantedPermissionIds;
}
