package com.example.demo.ann.service;

import com.example.demo.ann.dto.AnnListResponse;
import com.example.demo.ann.dto.AnnResponse;
import com.example.demo.ann.dto.AnnSaveRequest;
import com.example.demo.common.ApiPageResponse;
import reactor.core.publisher.Mono;

/**
 * 안내문구 서비스 계약. 구현체는 {@link AnnServiceImpl} 참고.
 */
public interface AnnService {

    /** 안내문구 목록 (최신순, 페이지네이션) */
    Mono<ApiPageResponse<AnnListResponse>> getAnns(int page, int size);

    /** 안내문구 상세 (대상 수신자 포함) */
    Mono<AnnResponse> getAnn(Long annId);

    /**
     * 안내문구 등록. 내용은 tb_ann, 대상 수신자는 tb_ann_receiver(1:N) 에 저장하고,
     * 수신자별 발송 대기 이력을 tb_ann_send_history 에 생성한다.
     */
    Mono<AnnResponse> createAnn(AnnSaveRequest request, String creator);

    /**
     * 안내문구 수정. 대상 수신자는 추가/제거된 것만 반영하여,
     * 유지되는 수신자의 발송 상태(status, send_count 등)는 보존한다.
     * 새로 추가된 수신자에 대해서만 발송 대기 이력을 생성한다.
     */
    Mono<AnnResponse> updateAnn(Long annId, AnnSaveRequest request, String editor);
}
