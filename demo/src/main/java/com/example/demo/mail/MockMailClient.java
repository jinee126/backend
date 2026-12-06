package com.example.demo.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

/**
 * 메일 API 가 준비되기 전 사용하는 가짜 클라이언트. 실제 호출 없이 항상 200 성공으로 응답한다.
 */
public class MockMailClient implements MailClient {

    private static final Logger log = LoggerFactory.getLogger(MockMailClient.class);

    @Override
    public Mono<MailSendResult> send(MailSendRequest request) {
        log.info("[MOCK] 메일 발송 to={}, subject={}", request.getTo(), request.getSubject());
        return Mono.just(MailSendResult.ok(200));
    }
}
