package com.example.demo.ann.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 안내문구 상세의 대상(수신자) 항목.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnReceiverResponse {
    private Long receiverId;
    private String name;
    private String email;
    private String recvYn;
    /** 최근 발송 상태 (READY 등) */
    private String status;
    private LocalDateTime lastSendDate;
    private Integer sendCount;
}
