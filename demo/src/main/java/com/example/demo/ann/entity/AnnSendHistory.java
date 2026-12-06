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
 * 메일 발송 REST API 응답을 받은 뒤, 결과에 따라 SUCCESS(200) / FAIL(500) 으로 저장된다.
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

    /** 발송 성공 이력 */
    public static AnnSendHistory success(Long annId, Long receiverId, String creator, LocalDateTime attemptDate) {
        AnnSendHistory history = base(annId, receiverId, creator, attemptDate, AnnSendStatus.SUCCESS);
        history.sendDate = LocalDateTime.now();
        return history;
    }

    /** 발송 실패 이력 */
    public static AnnSendHistory fail(Long annId, Long receiverId, String creator, LocalDateTime attemptDate,
                                      String errorMessage) {
        AnnSendHistory history = base(annId, receiverId, creator, attemptDate, AnnSendStatus.FAIL);
        history.errorMessage = errorMessage;
        return history;
    }

    private static AnnSendHistory base(Long annId, Long receiverId, String creator, LocalDateTime attemptDate,
                                       AnnSendStatus status) {
        AnnSendHistory history = new AnnSendHistory();
        history.annId = annId;
        history.receiverId = receiverId;
        history.status = status.getCode();
        history.creator = creator;
        history.attemptDate = attemptDate;
        history.createDate = LocalDateTime.now();
        history.updateDate = history.createDate;
        return history;
    }
}
