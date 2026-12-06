package com.example.demo.ann.models;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 안내문구 등록/수정 요청.
 * <pre>
 * {
 *   "title": "서비스 점검 안내",
 *   "type": "NOTICE",
 *   "contents": "&lt;p&gt;...&lt;/p&gt;",
 *   "creator": "hong",        // 등록 시
 *   "editor": "kim",          // 수정 시 (없으면 creator 사용)
 *   "receiver_ids": ["1", "2", "3"]
 * }
 * </pre>
 */
@Setter
@Getter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AnnContentRequest extends AnnContent {
    private List<String> receiverIds;
}
