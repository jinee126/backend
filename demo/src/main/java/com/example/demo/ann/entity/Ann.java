package com.example.demo.ann.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann - 안내문구
 * <p>
 * id 는 DB auto-increment 이므로 {@code Post} 와 동일하게 id == null 이면 INSERT 로 동작한다.
 * update_date 는 H2 에 ON UPDATE 가 없으므로 애플리케이션에서 갱신한다.
 */
@Data
@NoArgsConstructor
@Table("tb_ann")
public class Ann {

    @Id
    @Column("id")
    private Long id;

    @Column("title")
    private String title;

    /** 안내문구 유형 (공지/정책/보안/개인정보보호 등 - 공통코드 값) */
    @Column("type")
    private String type;

    /** 에디터 HTML 본문 */
    @Column("content")
    private String content;

    /** 삭제 여부 (soft delete) */
    @Column("disable")
    private boolean disable;

    @Column("creator")
    private String creator;

    @Column("editor")
    private String editor;

    @Column("create_date")
    private LocalDateTime createDate;

    @Column("update_date")
    private LocalDateTime updateDate;

    /** 신규 안내문구 생성용 생성자. id 는 DB 가 채운다. */
    public Ann(String title, String type, String content, String creator) {
        this.title = title;
        this.type = type;
        this.content = content;
        this.disable = false;
        this.creator = creator;
        this.editor = creator;
        this.createDate = LocalDateTime.now();
        this.updateDate = LocalDateTime.now();
    }

    /** 수정 화면 저장 시 변경 가능한 필드를 갱신한다. */
    public void update(String title, String type, String content, String editor) {
        this.title = title;
        this.type = type;
        this.content = content;
        this.editor = editor;
        this.updateDate = LocalDateTime.now();
    }
}
