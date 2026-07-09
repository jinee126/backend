package com.example.demo.board.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_post - 게시판 게시글
 * <p>
 * id 는 DB auto-increment(BIGINT IDENTITY) 이므로, R2DBC 는 id 가 null 인 인스턴스를
 * 신규(INSERT)로 판단한다. 따라서 {@link org.springframework.data.domain.Persistable}
 * 구현 없이도 신규/기존 구분이 동작한다. (tb_menu 처럼 PK 를 직접 부여하는 경우와 다름)
 */
@Data
@NoArgsConstructor
@Table("tb_post")
public class Post {

    @Id
    @Column("id")
    private Long id;

    @Column("title")
    private String title;

    @Column("content")
    private String content;

    @Column("author")
    private String author;

    @Column("view_count")
    private long viewCount;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    /** 신규 게시글 생성용 생성자. id 는 DB 가 채운다. */
    public Post(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.viewCount = 0L;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
