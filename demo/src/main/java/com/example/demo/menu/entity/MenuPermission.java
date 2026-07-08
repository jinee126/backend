package com.example.demo.menu.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_menu_permissions - 메뉴권한 (메뉴별로 정의된 액션 단위 권한)
 * <p>
 * id 는 auto-increment(IDENTITY) 이므로 save 시 null 로 두면 R2DBC 가 생성된 키를 채워준다.
 */
@Data
@NoArgsConstructor
@Table("tb_menu_permissions")
public class MenuPermission {

    @Id
    @Column("id")
    private Long id;

    @Column("permission_key")
    private String permissionKey;

    /** 소속 메뉴 id (tb_menu.id) */
    @Column("menu_id")
    private Integer menuId;

    /** READ / WRITE / DELETE 등의 액션 */
    @Column("action")
    private String action;

    @Column("description")
    private String description;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    public MenuPermission(String permissionKey, Integer menuId, String action, String description) {
        this.permissionKey = permissionKey;
        this.menuId = menuId;
        this.action = action;
        this.description = description;
    }
}
