package com.example.demo.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 메일 발송 REST API 설정. (application.properties 의 mail.api.*)
 *
 * @param mock     true 면 실제 호출 없이 항상 200 으로 응답한 것으로 처리
 * @param baseUrl  메일 API 서버 주소 (예: http://mail-api.internal)
 * @param sendPath 발송 엔드포인트 경로 (예: /api/v1/mail/send)
 * @param timeout  요청 타임아웃
 */
@ConfigurationProperties(prefix = "mail.api")
public record MailApiProperties(
        boolean mock,
        String baseUrl,
        String sendPath,
        Duration timeout
) {
    public MailApiProperties {
        if (sendPath == null || sendPath.isBlank()) {
            sendPath = "/api/v1/mail/send";
        }
        if (timeout == null) {
            timeout = Duration.ofSeconds(5);
        }
    }
}
