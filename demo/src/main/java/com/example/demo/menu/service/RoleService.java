package com.example.demo.menu.service;

import com.example.demo.menu.dto.CreateRoleRequest;
import com.example.demo.menu.dto.MenuCategoryGroup;
import com.example.demo.menu.dto.RolePermissionsByRole;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Role(역할) 기준 메뉴 권한 조회 서비스 계약.
 * <p>
 * 구현체는 {@link RolePermissionService} 참고.
 */
public interface RoleService {

    /**
     * role_name(AWS Cognito 그룹명 등) 으로 메뉴 권한을 조회한다. (프론트엔드 진입점)
     */
    Mono<RolePermissionsByRole> getMenuActionsByRoleName(String roleName);

    /**
     * roleId(UUID) 로 메뉴 권한을 조회한다.
     */
    Mono<RolePermissionsByRole> getMenuActionsByRoleId(UUID roleId);

    /**
     * 전체 Role 에 대한 메뉴 권한 목록. (Admin > Roles 메인화면에서 사용)
     */
    Flux<RolePermissionsByRole> listAllMenuActions();

    /**
     * 특정 Role 에 종속되지 않은, 전체 메뉴 트리를 조회한다.
     * <p>
     * Role 생성 화면에서 모든 메뉴/액션을 보여주고 권한을 선택하기 위한 용도이며,
     * 모든 액션은 {@code granted=false} 로 반환된다.
     */
    Mono<List<MenuCategoryGroup>> getAllMenus();

    /**
     * roleId(UUID) 의 부여 권한 집합을 통째로 교체하고, 갱신된 메뉴 권한 트리를 반환한다.
     *
     * @param roleId               대상 Role
     * @param grantedPermissionIds 새로 부여할 permissionId 집합
     */
    Mono<RolePermissionsByRole> updateRolePermissions(UUID roleId, Collection<Long> grantedPermissionIds);

    /**
     * Role 을 생성하고, 요청에 담긴 메뉴권한(permissionId) 매핑을 함께 저장한 뒤,
     * 생성된 Role 의 메뉴 권한 트리를 반환한다.
     */
    Mono<RolePermissionsByRole> createRole(CreateRoleRequest request);

    /**
     * Role 을 삭제한다. 해당 Role 의 메뉴권한 매핑(role_menu_permissions)도 함께 정리한다.
     */
    Mono<Void> deleteRole(UUID roleId);
}
