package com.example.demo.menu.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * tb_role_menu_permissions - 권한별 메뉴권한 매핑 (Role 에게 부여된 MenuPermission)
 */
@Data
@NoArgsConstructor
@Table("tb_role_menu_permissions")
public class RoleMenuPermission implements Persistable<UUID> {

    @Id
    @Column("id")
    private UUID id;

    @Column("role_id")
    private UUID roleId;

    @Column("permission_id")
    private Long permissionId;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Transient
    private boolean isNew = false;

    public RoleMenuPermission(UUID roleId, Long permissionId) {
        this.id = UUID.randomUUID();
        this.roleId = roleId;
        this.permissionId = permissionId;
        this.isNew = true;
    }
}
