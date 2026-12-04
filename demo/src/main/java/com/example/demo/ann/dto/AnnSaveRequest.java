package com.example.demo.ann.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 안내문구 등록/수정 요청 바디. (안내문구 등록/수정 화면의 저장 버튼)
 * <pre>
 * {
 *   "title": "서비스 점검 안내",
 *   "type": "NOTICE",
 *   "content": "&lt;p&gt;안녕하세요! ...&lt;/p&gt;",
 *   "receiverIds": [1, 2, 3]       // "대상" - 사용자 목록 팝업에서 선택한 수신자 ID
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnSaveRequest {
    private String title;
    private String type;
    private String content;
    private List<Long> receiverIds;
}
