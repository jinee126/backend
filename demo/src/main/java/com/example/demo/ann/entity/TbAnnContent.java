package com.example.demo.ann.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann_content - 안내문구
 * <p>
 * id 는 DB auto-increment. id == null 이면 신규(INSERT)로 판단한다.
 * createDate 는 null 이면 INSERT 에서 빠져 DB 기본값(CURRENT_TIMESTAMP)이 들어간다.
 */
@Data
@Table("tb_ann_content")
public class TbAnnContent implements Persistable<String> {

    @Id
    private String id;

    private String title;
    private String type;
    private String creator;
    private String editor;
    private String contents;

    private LocalDateTime createDate;
    private LocalDateTime updateDate;

    private Boolean disable = false;

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }
}
