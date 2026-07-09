package com.example.demo.common;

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
public record ApiPageResponse<T>(
        List<T> content,
        int pageNumber,
        long totalElements,
        int totalPages,
        int currentPage,
        boolean isLast
) {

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
