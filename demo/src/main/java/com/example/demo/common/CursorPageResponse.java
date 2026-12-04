package com.example.demo.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 커서(토큰) 기반 페이지네이션 응답.
 * <p>
 * 전체 개수/페이지 번호를 알 수 없는 소스(예: AWS Cognito ListUsers)에 사용한다.
 * 프론트는 {@code nextPaginationToken} 을 다음 요청에 그대로 넘겨 "다음" 페이지를 조회하고,
 * "이전"은 프론트가 지나온 토큰 이력을 스택으로 보관해 처리한다.
 * <pre>
 * {
 *   "content": [ ... ],
 *   "nextPaginationToken": "AAAA...",  // 다음 페이지가 없으면 null
 *   "isLast": false
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursorPageResponse<T> {

    private List<T> content;

    /** 다음 페이지 조회용 토큰. 마지막 페이지면 null. */
    private String nextPaginationToken;

    /** boolean 필드는 Jackson 이 "last" 로 축약하므로 JSON 키를 "isLast" 로 고정한다. */
    @JsonProperty("isLast")
    private boolean isLast;

    public static <T> CursorPageResponse<T> of(List<T> content, String nextPaginationToken) {
        return new CursorPageResponse<>(content, nextPaginationToken, nextPaginationToken == null);
    }
}
