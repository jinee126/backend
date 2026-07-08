package com.example.demo.menu.repository;

import com.example.demo.menu.entity.RoleMenuPermission;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.UUID;

public interface RoleMenuPermissionRepository extends R2dbcRepository<RoleMenuPermission, UUID> {

    /** 원본 Kotlin 의 findAllByRoleIdIn 대응 - 여러 Role 이 부여받은 매핑을 한번에 조회 */
    Flux<RoleMenuPermission> findAllByRoleIdIn(Collection<UUID> roleIds);

    Flux<RoleMenuPermission> findAllByRoleId(UUID roleId);
}
