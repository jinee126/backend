package com.example.demo.ann.service;

import com.example.demo.ann.models.AnnReceiverResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Set;

/**
 * 안내문구 ↔ 수신자 매핑(tb_ann_receiver) 서비스.
 */
public interface AnnReceiverService {

    /** 안내문구 상세용 대상 수신자 목록 (발송 상태 포함) */
    Flux<AnnReceiverResponse> getReceivers(String annId);

    /** 수신자 매핑 추가 */
    Mono<Long> insertAll(String annId, Collection<Long> receiverIds, String creator);

    /**
     * 기존 매핑과 비교해 제거된 수신자는 삭제, 새로 선택된 수신자만 추가한다.
     *
     * @return 새로 추가된 수신자 ID (메일 발송 대상)
     */
    Mono<Set<Long>> syncReceivers(String annId, Set<Long> receiverIds, String editor);
}
