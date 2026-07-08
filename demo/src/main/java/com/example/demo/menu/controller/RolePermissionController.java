package com.example.demo.menu.controller;

import com.example.demo.common.ApiResult;
import com.example.demo.menu.dto.RolePermissionsByRole;
import com.example.demo.menu.service.RolePermissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

/**
 * 권한(메뉴) 관련 API. (원본 Kotlin RolePermissionController 대응)
 * <p>
 * 프론트엔드는 AWS Cognito 그룹명(= tb_role.role_name) 을 문자열로 넘긴다.
 */
@RestController
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;

    public RolePermissionController(RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    /**
     * 프론트엔드 진입점: role_name(Cognito 그룹명) 으로 메뉴 목록 조회 (트리).
     * 예) GET /api/v1/menus?roleName=ADMIN
     */
    @GetMapping("/api/v1/menus")
    public Mono<ResponseEntity<ApiResult<RolePermissionsByRole>>> getMenuActionsByRoleName(
            @RequestParam("roleName") String roleName) {
        return rolePermissionService.getMenuActionsByRoleName(roleName)
                .map(menusByRole -> ResponseEntity.ok(ApiResult.success(menusByRole)));
    }

    /** roleId(UUID) 로 메뉴 목록 조회 (내부/관리용) */
    @GetMapping("/api/v1/roles/{roleId}/menus")
    public Mono<ResponseEntity<ApiResult<RolePermissionsByRole>>> getMenuActionsByRole(
            @PathVariable UUID roleId) {
        return rolePermissionService.getMenuActionsByRoleId(roleId)
                .map(menusByRole -> ResponseEntity.ok(ApiResult.success(menusByRole)));
    }

    /** Role 별 현재 적용된 전체 권한 목록 (Admin > Roles 메인화면에서 사용) */
    @GetMapping("/api/v1/admin/permissions/roles")
    public Mono<ResponseEntity<ApiResult<List<RolePermissionsByRole>>>> listAll() {
        return rolePermissionService.listAllMenuActions()
                .collectList()
                .map(list -> ResponseEntity.ok(ApiResult.success(list)));
    }
}
