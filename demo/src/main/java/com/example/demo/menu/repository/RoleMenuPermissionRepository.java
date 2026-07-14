package com.example.demo.menu.repository;

import com.example.demo.menu.entity.RoleMenuPermission;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.UUID;

public interface RoleMenuPermissionRepository extends R2dbcRepository<RoleMenuPermission, UUID> {

    /** 원본 Kotlin 의 findAllByRoleIdIn 대응 - 여러 Role 이 부여받은 매핑을 한번에 조회 */
    Flux<RoleMenuPermission> findAllByRoleIdIn(Collection<UUID> roleIds);

    Flux<RoleMenuPermission> findAllByRoleId(UUID roleId);

    /** 특정 Role 의 모든 권한 매핑 삭제 (권한 집합 교체 시 사용) */
    Mono<Void> deleteAllByRoleId(UUID roleId);

    /** 주어진 permissionId 들을 참조하는 매핑 전체 삭제 (메뉴/권한 삭제 시 정리용) */
    Mono<Void> deleteAllByPermissionIdIn(Collection<Long> permissionIds);
}
