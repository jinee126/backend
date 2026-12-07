package com.example.demo.ann.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 발송 이력 목록 조회용 projection.
 * <p>
 * tb_ann_send_history 에 tb_ann_content(제목) / tb_receiver(수신자명) 를 조인한 1행을 담는다.
 * 엔티티(TbAnnSendHistory)에는 제목/수신자명 컬럼이 없으므로 별도 매핑 클래스를 둔다.
 * (프로퍼티명 camelCase → 컬럼명 snake_case 로 매핑된다. 예: annTitle ↔ ann_title)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnSendHistoryRow {
    private Long id;
    private Long annId;
    private Long receiverId;
    private int status;
    private String errorMessage;
    private LocalDateTime attemptDate;
    private LocalDateTime sendDate;
    private String creator;
    private LocalDateTime createDate;
    /** 조인: tb_ann_content.title */
    private String annTitle;
    /** 조인: tb_receiver.name */
    private String receiverName;
}
