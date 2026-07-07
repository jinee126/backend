package com.example.demo.menu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * tb_menu - 메뉴 (parent_id 로 self-reference 트리 구조를 이룬다)
 * <p>
 * Level 1(카테고리) -> Level 2(서브메뉴) -> Level 3(리프메뉴) 최대 3-depth.
 */
@Entity
@Table(name = "tb_menu")
public class Menu {

    /** tb_menu.id 는 INTEGER PK (auto-increment 아님, 명시적 지정) */
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "menu_key", length = 50, nullable = false, unique = true)
    private String menuKey;

    @Column(name = "menu_name", length = 100, nullable = false)
    private String menuName;

    @Column(name = "path", length = 200)
    private String path;

    /** 부모 메뉴 id. root 메뉴는 null. (연관관계 대신 FK 값만 보관하여 조회 로직에서 groupBy 로 조립) */
    @Column(name = "parent_id")
    private Integer parentId;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Menu() {
    }

    public Menu(Integer id, String menuKey, String menuName, String path, Integer parentId, int displayOrder) {
        this.id = id;
        this.menuKey = menuKey;
        this.menuName = menuName;
        this.path = path;
        this.parentId = parentId;
        this.displayOrder = displayOrder;
    }

    public Integer getId() {
        return id;
    }

    public String getMenuKey() {
        return menuKey;
    }

    public String getMenuName() {
        return menuName;
    }

    public String getPath() {
        return path;
    }

    public Integer getParentId() {
        return parentId;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }
}
