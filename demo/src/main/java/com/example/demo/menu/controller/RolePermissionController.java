package com.example.demo.menu.controller;

import com.example.demo.common.ApiResult;
import com.example.demo.menu.dto.RolePermissionsByRole;
import com.example.demo.menu.service.RolePermissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * 권한(메뉴) 관련 API. (원본 Kotlin RolePermissionController 대응)
 * <p>
 * 원본의 {@code GET /api/v1/menus/me} 는 로그인 사용자(@CurrentUser)의 roleId 로 조회하지만,
 * 이 데모에는 인증 인프라가 없으므로 roleId 를 경로 변수로 받는 형태로 제공한다.
 */
@RestController
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;

    public RolePermissionController(RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    /** 특정 Role 의 메뉴 목록 조회 (트리) */
    @GetMapping("/api/v1/roles/{roleId}/menus")
    public ResponseEntity<ApiResult<RolePermissionsByRole>> getMenuActionsByRole(
            @PathVariable UUID roleId) {
        RolePermissionsByRole menusByRole = rolePermissionService.getMenuActionsByRoleId(roleId);
        return ResponseEntity.ok(ApiResult.success(menusByRole));
    }

    /** Role 별 현재 적용된 전체 권한 목록 (Admin > Roles 메인화면에서 사용) */
    @GetMapping("/api/v1/admin/permissions/roles")
    public ResponseEntity<ApiResult<List<RolePermissionsByRole>>> listAll() {
        return ResponseEntity.ok(ApiResult.success(rolePermissionService.listAllMenuActions()));
    }
}
