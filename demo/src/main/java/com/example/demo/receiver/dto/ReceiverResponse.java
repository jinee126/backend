package com.example.demo.receiver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 수신자 응답 항목. (안내문구 등록 화면의 "사용자 목록" 팝업 행)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReceiverResponse {
    private String id;
    private String name;
    private String email;
    /** 알림 허용 여부 (Y/N) */
    private String recvYn;
}
