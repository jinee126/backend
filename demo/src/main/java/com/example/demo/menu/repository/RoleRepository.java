package com.example.demo.menu.repository;

import com.example.demo.menu.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {

    /** role_name(고유값) 으로 Role 조회. 프론트엔드가 Cognito 그룹명을 넘길 때 사용 */
    Optional<Role> findByRoleName(String roleName);
}
