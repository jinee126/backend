package com.example.demo.menu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * tb_role_menu_permissions - 권한별 메뉴권한 매핑 (Role 에게 부여된 MenuPermission)
 */
@Entity
@Table(name = "tb_role_menu_permissions")
public class RoleMenuPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "role_id", nullable = false)
    private UUID roleId;

    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected RoleMenuPermission() {
    }

    public RoleMenuPermission(UUID roleId, Long permissionId) {
        this.roleId = roleId;
        this.permissionId = permissionId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRoleId() {
        return roleId;
    }

    public Long getPermissionId() {
        return permissionId;
    }
}
