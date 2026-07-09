package com.example.demo.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 페이지네이션 공통 응답. (원본 Kotlin 의 ApiPageResponse 대응)
 * <p>
 * 프론트엔드와의 통신 규약(JSON 스키마):
 * <pre>
 * {
 *   "content": [ ... ],
 *   "pageNumber": 0,
 *   "totalElements": 123,
 *   "totalPages": 13,
 *   "currentPage": 0,
 *   "isLast": false
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiPageResponse<T> {

    private List<T> content;
    private int pageNumber;
    private long totalElements;
    private int totalPages;
    private int currentPage;

    /** boolean 필드는 Jackson 이 "last" 로 축약하므로, JSON 키를 "isLast" 로 고정한다. */
    @JsonProperty("isLast")
    private boolean isLast;

    /**
     * 원본 Kotlin 의 companion object of(...) 대응.
     * 파라미터 순서는 Kotlin 규격과 동일하게 유지한다.
     */
    public static <T> ApiPageResponse<T> of(
            List<T> content,
            long totalElements,
            int pageNumber,
            int totalPages,
            int currentPage,
            boolean isLast
    ) {
        return new ApiPageResponse<>(content, pageNumber, totalElements, totalPages, currentPage, isLast);
    }
}
