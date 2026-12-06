package com.example.demo.mail;

/**
 * 메일 발송 REST API 호출 결과.
 *
 * @param success      2xx 응답이면 true
 * @param statusCode   HTTP 상태 코드 (연결 실패/타임아웃 등 응답이 없으면 null)
 * @param errorMessage 실패 사유 (성공 시 null)
 */
public record MailSendResult(boolean success, Integer statusCode, String errorMessage) {

    public static MailSendResult ok(int statusCode) {
        return new MailSendResult(true, statusCode, null);
    }

    public static MailSendResult fail(Integer statusCode, String errorMessage) {
        return new MailSendResult(false, statusCode, errorMessage);
    }
}
