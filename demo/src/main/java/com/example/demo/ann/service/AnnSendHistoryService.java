package com.example.demo.ann.service;

import com.example.demo.ann.models.AnnSendHistory;
import com.example.demo.common.ApiPageResponse;
import reactor.core.publisher.Mono;

public interface AnnSendHistoryService {

    /**
     * 발송 이력 목록 (최신순 페이지네이션).
     *
     * @param annId      안내문구 id 로 필터 (null/빈 값이면 전체)
     * @param receiverId 수신자 id 로 필터 (null/빈 값이면 전체)
     * @param status     상태 코드로 필터 (null 이면 전체)
     */
    Mono<ApiPageResponse<AnnSendHistory>> gets(String annId, String receiverId, Integer status, int page, int size);

    /** 발송 이력 단건 조회. 없으면 404. */
    Mono<AnnSendHistory> get(String id);
}
