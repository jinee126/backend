package com.example.demo.menu.service;

import com.example.demo.menu.dto.RolePermissionsByRole;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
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
     * roleId(UUID) 의 부여 권한 집합을 통째로 교체하고, 갱신된 메뉴 권한 트리를 반환한다.
     *
     * @param roleId               대상 Role
     * @param grantedPermissionIds 새로 부여할 permissionId 집합
     */
    Mono<RolePermissionsByRole> updateRolePermissions(UUID roleId, Collection<Long> grantedPermissionIds);
}
