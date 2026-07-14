package com.example.demo.menu.repository;

import com.example.demo.menu.entity.MenuPermission;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MenuPermissionRepository extends R2dbcRepository<MenuPermission, Long> {

    /** 특정 메뉴에 정의된 권한 목록 */
    Flux<MenuPermission> findAllByMenuId(Integer menuId);

    /** 특정 메뉴의 권한 전체 삭제 (메뉴 삭제 시 사용) */
    Mono<Void> deleteAllByMenuId(Integer menuId);
}
