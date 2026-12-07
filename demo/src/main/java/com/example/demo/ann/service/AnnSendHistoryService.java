package com.example.demo.ann.service;

import com.example.demo.ann.models.AnnSendHistory;
import com.example.demo.common.ApiPageResponse;
import reactor.core.publisher.Mono;

public interface AnnSendHistoryService {

    /**
     * 발송 이력 목록 (최신순 페이지네이션).
     * <p>
     * 삭제된 안내문구(tb_ann_content.disable = true)의 이력은 제외된다.
     *
     * @param keyword 안내문구 제목 또는 수신자 이름 검색어 (null/빈 값이면 전체)
     */
    Mono<ApiPageResponse<AnnSendHistory>> gets(String keyword, int page, int size);

    /** 발송 이력 단건 조회. 없으면 404. */
    Mono<AnnSendHistory> get(String id);
}
