package com.example.demo.menu.repository;

import com.example.demo.menu.entity.Role;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RoleRepository extends R2dbcRepository<Role, UUID> {

    /** role_name(고유값) 으로 Role 조회. 프론트엔드가 Cognito 그룹명을 넘길 때 사용 */
    Mono<Role> findByRoleName(String roleName);
}
