package com.example.demo.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * WebClient 로 메일 발송 REST API 를 호출하는 클라이언트.
 * <p>
 * 2xx 는 성공, 그 외 응답/연결 실패/타임아웃은 실패 결과로 변환한다. (예외를 밖으로 던지지 않음)
 */
public class HttpMailClient implements MailClient {

    private static final Logger log = LoggerFactory.getLogger(HttpMailClient.class);

    private final WebClient webClient;
    private final String sendPath;
    private final Duration timeout;

    public HttpMailClient(WebClient webClient, String sendPath, Duration timeout) {
        this.webClient = webClient;
        this.sendPath = sendPath;
        this.timeout = timeout;
    }

    @Override
    public Mono<MailSendResult> send(MailSendRequest request) {
        return webClient.post()
                .uri(sendPath)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .toBodilessEntity()
                .timeout(timeout)
                .map(response -> MailSendResult.ok(response.getStatusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> {
                    log.warn("메일 API 오류 응답 to={}, status={}", request.getTo(), ex.getStatusCode().value());
                    return Mono.just(MailSendResult.fail(ex.getStatusCode().value(),
                            "HTTP " + ex.getStatusCode().value() + " " + ex.getResponseBodyAsString()));
                })
                .onErrorResume(ex -> {
                    log.warn("메일 API 호출 실패 to={}", request.getTo(), ex);
                    return Mono.just(MailSendResult.fail(null, ex.getClass().getSimpleName() + ": " + ex.getMessage()));
                });
    }
}
