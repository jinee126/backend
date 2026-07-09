package com.example.demo.board.service;

import com.example.demo.board.dto.PostResponse;
import com.example.demo.common.ApiPageResponse;
import reactor.core.publisher.Mono;

/**
 * 게시판 조회 서비스 계약.
 * <p>
 * 구현체는 {@link PostServiceImpl} 참고.
 */
public interface PostService {

    /**
     * 게시글 목록을 최신순(created_at DESC)으로 페이지네이션하여 조회한다.
     *
     * @param page 0-based 페이지 번호
     * @param size 페이지 당 건수
     */
    Mono<ApiPageResponse<PostResponse>> getPosts(int page, int size);
}
