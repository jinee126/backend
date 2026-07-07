package com.example.demo.menu.repository;

import com.example.demo.menu.entity.RoleMenuPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RoleMenuPermissionRepository extends JpaRepository<RoleMenuPermission, UUID> {

    /** 원본 Kotlin 의 findAllByRoleIdIn 대응 - 여러 Role 이 부여받은 매핑을 한번에 조회 */
    List<RoleMenuPermission> findAllByRoleIdIn(Collection<UUID> roleIds);

    List<RoleMenuPermission> findAllByRoleId(UUID roleId);
}
