package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

/**
 * 안내문구 (목록 항목 / 요청 공통 필드)
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnContent {
    private String id;
    private String title;
    private String type;
    private String contents;
    private String creator;
    private String editor;
    private String createDate;
    /** 해당 안내문구의 대상 수신자 수 (tb_ann_receiver) */
    private Integer receiverCount;
}
