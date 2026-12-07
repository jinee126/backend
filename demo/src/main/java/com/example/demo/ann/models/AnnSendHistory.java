package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

/**
 * 안내문구 발송 이력 조회 응답. (tb_ann_send_history 1행 = 1건)
 * <p>
 * status 는 숫자 코드(100/200/500)와, 사람이 읽을 수 있는 라벨(PENDING/SUCCESS/FAIL)을 함께 내려준다.
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnSendHistory {
    private Long id;
    private Long annId;
    /** 안내문구 제목 (tb_ann_content.title) */
    private String annTitle;
    private Long receiverId;
    /** 수신자 이름 (tb_receiver.name) */
    private String receiverName;
    /** 발송 상태 코드 (100 대기 / 200 성공 / 500 실패) */
    private Integer status;
    /** 발송 상태 라벨 (PENDING / SUCCESS / FAIL) */
    private String statusLabel;
    /** 실패 사유 (실패 시에만) */
    private String errorMessage;
    /** 발송 시도 일시 */
    private String attemptDate;
    /** 발송 성공 일시 (실패 시 null) */
    private String sendDate;
    private String creator;
    private String createDate;
}
