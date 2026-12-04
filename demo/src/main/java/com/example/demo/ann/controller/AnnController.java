package com.example.demo.ann.controller;

import com.example.demo.ann.dto.AnnListResponse;
import com.example.demo.ann.dto.AnnResponse;
import com.example.demo.ann.dto.AnnSaveRequest;
import com.example.demo.ann.service.AnnService;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ApiResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * 안내문구 API. (게시판 {@code PostController} 형식 동일: ApiResult 로 감싸 응답)
 * <p>
 * 등록자/수정자(creator/editor)는 요청 바디가 아닌 Cognito Access Token 의 username 으로 채운다.
 */
@RestController
public class AnnController {

    private final AnnService annService;

    public AnnController(AnnService annService) {
        this.annService = annService;
    }

    /**
     * 안내문구 목록 조회 (페이지네이션).
     * 예) GET /api/v1/anns?page=0&size=10
     */
    @GetMapping("/api/v1/anns")
    public Mono<ResponseEntity<ApiResult<ApiPageResponse<AnnListResponse>>>> getAnns(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return annService.getAnns(page, size)
                .map(ApiResult::success);
    }

    /**
     * 안내문구 상세 조회 (수정 화면 진입 시).
     * 예) GET /api/v1/anns/{annId}
     */
    @GetMapping("/api/v1/anns/{annId}")
    public Mono<ResponseEntity<ApiResult<AnnResponse>>> getAnn(@PathVariable Long annId) {
        return annService.getAnn(annId)
                .map(ApiResult::success);
    }

    /**
     * 안내문구 등록.
     * 예) POST /api/v1/anns  body: { "title": "...", "type": "NOTICE", "content": "...", "receiverIds": [1, 2] }
     */
    @PostMapping("/api/v1/anns")
    public Mono<ResponseEntity<ApiResult<AnnResponse>>> createAnn(
            @RequestBody AnnSaveRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return annService.createAnn(request, currentUser(jwt))
                .map(result -> ApiResult.success(result, HttpStatus.CREATED));
    }

    /**
     * 안내문구 수정.
     * 예) PUT /api/v1/anns/{annId}  body: 등록과 동일
     */
    @PutMapping("/api/v1/anns/{annId}")
    public Mono<ResponseEntity<ApiResult<AnnResponse>>> updateAnn(
            @PathVariable Long annId,
            @RequestBody AnnSaveRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return annService.updateAnn(annId, request, currentUser(jwt))
                .map(ApiResult::success);
    }

    /** Cognito Access Token 의 username (없으면 sub) */
    private static String currentUser(Jwt jwt) {
        if (jwt == null) {
            return "anonymous";
        }
        String username = jwt.getClaimAsString("username");
        return username != null ? username : jwt.getSubject();
    }
}
