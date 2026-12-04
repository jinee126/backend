package com.example.demo.ann.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann_send_history - 안내문구 발송 이력
 * <p>
 * 수신자 1명에게 1번 발송(시도)할 때마다 1행이 쌓인다.
 * 안내문구 저장 시 {@link AnnSendStatus#PENDING}(100) 으로 생성되고,
 * 메일 발송 결과에 따라 SUCCESS(200) / FAIL(500) 으로 갱신된다.
 */
@Data
@NoArgsConstructor
@Table("tb_ann_send_history")
public class AnnSendHistory {

    @Id
    @Column("id")
    private Long id;

    @Column("ann_id")
    private Long annId;

    @Column("receiver_id")
    private Long receiverId;

    /** 발송 상태 코드 ({@link AnnSendStatus}) */
    @Column("status")
    private short status;

    @Column("error_message")
    private String errorMessage;

    @Column("attempt_date")
    private LocalDateTime attemptDate;

    @Column("send_date")
    private LocalDateTime sendDate;

    /** 발송 요청자 */
    @Column("creator")
    private String creator;

    @Column("create_date")
    private LocalDateTime createDate;

    @Column("update_date")
    private LocalDateTime updateDate;

    /** 발송 대기(PENDING) 이력 생성 */
    public static AnnSendHistory pending(Long annId, Long receiverId, String creator) {
        AnnSendHistory history = new AnnSendHistory();
        history.annId = annId;
        history.receiverId = receiverId;
        history.status = AnnSendStatus.PENDING.getCode();
        history.creator = creator;
        history.createDate = LocalDateTime.now();
        history.updateDate = history.createDate;
        return history;
    }
}
