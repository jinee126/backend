package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 안내문구 상세 응답 (대상 수신자 포함)
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnContentReponse {
    private String id;
    private String title;
    private String type;
    private String contents;
    private List<AnnReceiverResponse> receivers;
    private String creator;
    private String editor;
    private LocalDateTime createDate;
    private LocalDateTime updateDate;
}
