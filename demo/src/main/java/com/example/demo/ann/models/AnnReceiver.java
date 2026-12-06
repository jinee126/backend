package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

/**
 * 안내문구 ↔ 수신자 매핑
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnReceiver {
    private String annId;
    private Long receiverId;
    private String creator;
}
