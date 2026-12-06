package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 안내문구 상세의 대상(수신자) 항목.
 * status / lastSendDate / sendCount 는 tb_ann_send_history 에서 계산한다.
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnReceiverResponse {
    private String receiverId;
    private String name;
    private String email;
    private String recvYn;
    /** 최근 발송 상태 코드 (200 성공 / 500 실패, 발송 이력 없으면 null) */
    private String status;
    /** 최근 발송 성공일 */
    private LocalDateTime lastSendDate;
    /** 누적 발송 시도 횟수 */
    private Integer sendCount;
}
