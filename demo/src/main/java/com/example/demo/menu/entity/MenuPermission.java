package com.example.demo.menu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * tb_menu_permissions - 메뉴권한 (메뉴별로 정의된 액션 단위 권한)
 */
@Entity
@Table(name = "tb_menu_permissions")
public class MenuPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "permission_key", length = 100, nullable = false, unique = true)
    private String permissionKey;

    /** 소속 메뉴 id (tb_menu.id) */
    @Column(name = "menu_id", nullable = false)
    private Integer menuId;

    /** READ / WRITE / DELETE 등의 액션 */
    @Column(name = "action", length = 20, nullable = false)
    private String action;

    @Column(name = "description", length = 200)
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected MenuPermission() {
    }

    public MenuPermission(String permissionKey, Integer menuId, String action, String description) {
        this.permissionKey = permissionKey;
        this.menuId = menuId;
        this.action = action;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getPermissionKey() {
        return permissionKey;
    }

    public Integer getMenuId() {
        return menuId;
    }

    public String getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }
}
