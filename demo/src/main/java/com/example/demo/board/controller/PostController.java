package com.example.demo.board.controller;

import com.example.demo.board.dto.PostResponse;
import com.example.demo.board.service.PostService;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ApiResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * 게시판 API.
 * <p>
 * 페이지네이션 목록은 {@link ApiPageResponse} 로 감싸고, 다른 엔드포인트와 동일하게
 * 다시 공통 래퍼 {@link ApiResult} 의 data 에 담아 응답한다.
 */
@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * 게시판 목록 조회 (페이지네이션).
     * 예) GET /api/v1/posts?page=0&size=10
     */
    @GetMapping("/api/v1/posts")
    public Mono<ResponseEntity<ApiResult<ApiPageResponse<PostResponse>>>> getPosts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.getPosts(page, size)
                .map(ApiResult::success);
    }
}
