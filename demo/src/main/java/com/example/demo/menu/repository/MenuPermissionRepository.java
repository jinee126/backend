package com.example.demo.menu.repository;

import com.example.demo.menu.entity.MenuPermission;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface MenuPermissionRepository extends R2dbcRepository<MenuPermission, Long> {
}
