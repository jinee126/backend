package com.example.demo.mail;

import reactor.core.publisher.Mono;

/**
 * 메일 발송 클라이언트.
 * <p>
 * 구현체는 {@code mail.api.mock} 설정으로 선택한다.
 * <ul>
 *     <li>{@link MockMailClient} (기본값, mock=true): 실제 호출 없이 항상 200 성공</li>
 *     <li>{@link HttpMailClient} (mock=false): WebClient 로 메일 REST API 호출</li>
 * </ul>
 * 구현체는 오류를 던지지 않고, 실패도 {@link MailSendResult} 로 돌려준다.
 */
public interface MailClient {

    Mono<MailSendResult> send(MailSendRequest request);
}
