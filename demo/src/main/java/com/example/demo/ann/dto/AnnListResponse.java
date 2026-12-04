package com.example.demo.ann.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 안내문구 목록 응답 항목. (본문/수신자는 제외)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnListResponse {
    private Long id;
    private String title;
    private String type;
    private String creator;
    private LocalDateTime createDate;
    private LocalDateTime updateDate;
}
