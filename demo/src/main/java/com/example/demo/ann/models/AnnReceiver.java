package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

/**
 * 안내문구 ↔ 수신자 매핑 (서비스 내부용 모델)
 * <p>
 * id 는 AnnContentServiceImpl 진입 시 String → Long 으로 한 번 변환되므로 Long 으로 받는다.
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnReceiver {
    private Long annId;
    private Long receiverId;
    private String creator;
}
