package com.example.demo.ann.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 안내문구 상세 응답. (등록/수정 결과 및 상세조회)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnResponse {
    private Long id;
    private String title;
    private String type;
    private String content;
    private List<AnnReceiverResponse> receivers;
    private String creator;
    private String editor;
    private LocalDateTime createDate;
    private LocalDateTime updateDate;
}
