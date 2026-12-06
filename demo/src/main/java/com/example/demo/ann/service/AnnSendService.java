package com.example.demo.ann.service;

import com.example.demo.ann.entity.TbAnnContent;
import reactor.core.publisher.Mono;

import java.util.Collection;

/**
 * 안내문구 메일 발송 서비스.
 */
public interface AnnSendService {

    /**
     * 안내문구를 지정한 수신자들에게 메일로 발송하고, 수신자별 결과를
     * tb_ann_send_history 에 저장한다. (성공 200 / 실패 500)
     *
     * @param ann         발송할 안내문구
     * @param receiverIds 발송 대상 수신자 ID
     * @param requester   발송 요청자 (이력의 creator)
     */
    Mono<Void> send(TbAnnContent ann, Collection<Long> receiverIds, String requester);
}
