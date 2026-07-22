package com.example.demo.menu.controller;

import com.example.demo.common.ApiResult;
import com.example.demo.menu.dto.CreateRoleRequest;
import com.example.demo.menu.dto.MenuCategoryGroup;
import com.example.demo.menu.dto.RolePermissionsByRole;
import com.example.demo.menu.dto.UpdateRolePermissionsRequest;
import com.example.demo.menu.service.RolePermissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
                .map(ApiResult::success);
    }

    /** roleId(UUID) 로 메뉴 목록 조회 (내부/관리용) */
    @GetMapping("/api/v1/roles/{roleId}/menus")
    public Mono<ResponseEntity<ApiResult<RolePermissionsByRole>>> getMenuActionsByRole(
            @PathVariable UUID roleId) {
        return rolePermissionService.getMenuActionsByRoleId(roleId)
                .map(ApiResult::success);
    }

    /**
     * 전체 메뉴 트리 조회 (Role 생성 화면용). 모든 메뉴/액션을 granted=false 로 반환한다.
     * 예) GET /api/v1/menus/all
     */
    @GetMapping("/api/v1/menus/all")
    public Mono<ResponseEntity<ApiResult<List<MenuCategoryGroup>>>> getAllMenus() {
        return rolePermissionService.getAllMenus()
                .map(ApiResult::success);
    }

    /** Role 별 현재 적용된 전체 권한 목록 (Admin > Roles 메인화면에서 사용) */
    @GetMapping("/api/v1/admin/permissions/roles")
    public Mono<ResponseEntity<ApiResult<List<RolePermissionsByRole>>>> listAll() {
        return rolePermissionService.listAllMenuActions()
                .collectList()
                .map(ApiResult::success);
    }

    /**
     * roleId 의 부여 권한 집합을 교체(저장)한다. (메뉴 관리 화면의 저장 버튼)
     * 예) PUT /api/v1/roles/{roleId}/permissions  body: { "grantedPermissionIds": [1, 3] }
     */
    @PutMapping("/api/v1/roles/{roleId}/permissions")
    public Mono<ResponseEntity<ApiResult<RolePermissionsByRole>>> updatePermissions(
            @PathVariable UUID roleId,
            @RequestBody UpdateRolePermissionsRequest request) {
        return rolePermissionService.updateRolePermissions(roleId, request.getGrantedPermissionIds())
                .map(ApiResult::success);
    }

    /**
     * Role 을 생성(저장)한다. Role 기본 정보와 함께 최초 부여할 메뉴권한 매핑도 저장한다.
     * 예) POST /api/v1/roles  body: { "roleName": "ADMIN", "description": "...", "grantedPermissionIds": [1, 3] }
     */
    @PostMapping("/api/v1/roles")
    public Mono<ResponseEntity<ApiResult<RolePermissionsByRole>>> createRole(
            @RequestBody CreateRoleRequest request) {
        return rolePermissionService.createRole(request)
                .map(result -> ApiResult.success(result, HttpStatus.CREATED));
    }

    /**
     * Role 을 삭제한다. 해당 Role 의 메뉴권한 매핑도 함께 삭제된다.
     * 예) DELETE /api/v1/roles/{roleId}
     */
    @DeleteMapping("/api/v1/roles/{roleId}")
    public Mono<ResponseEntity<ApiResult<Void>>> deleteRole(@PathVariable UUID roleId) {
        return rolePermissionService.deleteRole(roleId)
                .then(Mono.fromSupplier(() -> ApiResult.success(HttpStatus.OK, "Role 이 삭제되었습니다.")));
    }
}
