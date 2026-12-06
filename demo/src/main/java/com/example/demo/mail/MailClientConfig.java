package com.example.demo.mail;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * 메일 클라이언트 빈 설정. {@code mail.api.mock} 값으로 구현체를 고른다. (미지정 시 mock)
 */
@Configuration
@EnableConfigurationProperties(MailApiProperties.class)
public class MailClientConfig {

    @Bean
    @ConditionalOnProperty(name = "mail.api.mock", havingValue = "true", matchIfMissing = true)
    public MailClient mockMailClient() {
        return new MockMailClient();
    }

    @Bean
    @ConditionalOnProperty(name = "mail.api.mock", havingValue = "false")
    public MailClient httpMailClient(MailApiProperties properties) {
        WebClient webClient = WebClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
        return new HttpMailClient(webClient, properties.sendPath(), properties.timeout());
    }
}
