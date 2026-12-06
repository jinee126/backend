package com.example.demo.mail;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 메일 발송 REST API 요청 바디.
 * <p>
 * TODO: 실제 메일 API 스펙이 정해지면 필드명/구조를 맞춘다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailSendRequest {
    /** 수신자 이메일 */
    private String to;
    /** 수신자명 */
    private String toName;
    /** 메일 제목 */
    private String subject;
    /** 메일 본문 (HTML) */
    private String content;
}
