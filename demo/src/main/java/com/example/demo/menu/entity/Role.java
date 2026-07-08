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
 * tb_role - 권한(Role)
 * <p>
 * UUID PK 는 JPA 의 @GeneratedValue 대신 애플리케이션에서 생성한다. (R2DBC 는 UUID 자동생성 미지원)
 */
@Data
@NoArgsConstructor
@Table("tb_role")
public class Role implements Persistable<UUID> {

    @Id
    @Column("id")
    private UUID id;

    @Column("role_name")
    private String roleName;

    @Column("description")
    private String description;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNew = false;

    public Role(String roleName, String description) {
        this.id = UUID.randomUUID();
        this.roleName = roleName;
        this.description = description;
        this.isNew = true;
    }
}
