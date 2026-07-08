package com.example.demo.menu.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_menu - 메뉴 (parent_id 로 self-reference 트리 구조를 이룬다)
 * <p>
 * Level 1(카테고리) -> Level 2(서브메뉴) -> Level 3(리프메뉴) 최대 3-depth.
 * <p>
 * id 는 auto-increment 가 아닌 명시적 INTEGER PK 이므로, R2DBC 가 save 시 UPDATE 가 아닌
 * INSERT 로 처리하도록 {@link Persistable#isNew()} 를 구현한다.
 * ({@code @Data} 가 생성하는 {@code getId()}, {@code isNew()} 가 계약을 충족한다.)
 */
@Data
@NoArgsConstructor
@Table("tb_menu")
public class Menu implements Persistable<Integer> {

    @Id
    @Column("id")
    private Integer id;

    @Column("menu_key")
    private String menuKey;

    @Column("menu_name")
    private String menuName;

    @Column("path")
    private String path;

    /** 부모 메뉴 id. root 메뉴는 null. (연관관계 대신 FK 값만 보관하여 조회 로직에서 groupBy 로 조립) */
    @Column("parent_id")
    private Integer parentId;

    @Column("display_order")
    private int displayOrder;

    @Column("is_active")
    private boolean active = true;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    /** R2DBC 로 DB 에서 로드된 인스턴스는 신규가 아니다. (no-arg 생성자 경로 -> false) */
    @Transient
    private boolean isNew = false;

    public Menu(Integer id, String menuKey, String menuName, String path, Integer parentId, int displayOrder) {
        this.id = id;
        this.menuKey = menuKey;
        this.menuName = menuName;
        this.path = path;
        this.parentId = parentId;
        this.displayOrder = displayOrder;
        this.isNew = true;
    }
}
