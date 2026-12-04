package com.example.demo.receiver.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_receiver - 안내문구 수신자
 * <p>
 * id 는 DB auto-increment 이므로 {@code Post} 와 동일하게 id == null 이면 INSERT 로 동작한다.
 */
@Data
@NoArgsConstructor
@Table("tb_receiver")
public class Receiver {

    @Id
    @Column("id")
    private Long id;

    @Column("name")
    private String name;

    @Column("email")
    private String email;

    /** 알림 허용 여부 (Y/N) */
    @Column("recv_yn")
    private String recvYn;

    @Column("creator")
    private String creator;

    @Column("editor")
    private String editor;

    @Column("create_date")
    private LocalDateTime createDate;

    @Column("update_date")
    private LocalDateTime updateDate;

    /** 신규 수신자 생성용 생성자. id 는 DB 가 채운다. */
    public Receiver(String name, String email, String recvYn, String creator) {
        this.name = name;
        this.email = email;
        this.recvYn = recvYn;
        this.creator = creator;
        this.editor = creator;
        this.createDate = LocalDateTime.now();
        this.updateDate = LocalDateTime.now();
    }
}
