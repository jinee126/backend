package com.example.demo.ann.service;

import com.example.demo.ann.models.AnnContent;
import com.example.demo.ann.models.AnnContentReponse;
import com.example.demo.ann.models.AnnContentRequest;
import com.example.demo.common.ApiPageResponse;
import reactor.core.publisher.Mono;

import java.util.List;

public interface AnnContentService {

    /**
     * 안내문구 등록. 내용은 tb_ann_content, 대상 수신자는 tb_ann_receiver(1:N) 에 저장하고,
     * 커밋 후 수신자별로 메일을 발송해 결과를 tb_ann_send_history 에 저장한다.
     *
     * @return 생성된 안내문구 id
     */
    Mono<String> create(AnnContentRequest req);

    /** 안내문구 목록 (제목 keyword 검색, 최신순 페이지네이션) */
    Mono<ApiPageResponse<AnnContent>> gets(String keyword, int page, int size);

    /** 안내문구 상세 (대상 수신자 + 발송 상태 포함) */
    Mono<AnnContentReponse> get(String id);

    /**
     * 안내문구 수정. 수신자는 추가/제거된 것만 반영하고,
     * 메일은 새로 추가된 수신자에게만 발송한다.
     *
     * @return 수정된 안내문구 id
     */
    Mono<String> update(String id, AnnContentRequest req);

    /**
     * 안내문구 삭제(소프트 삭제, 여러 건). 행을 지우지 않고 disable = true 로 바꿔
     * 목록/상세 조회에서 제외되도록 한다. 수신자/발송 이력은 그대로 둔다.
     * 없는(이미 삭제됐거나 존재하지 않는) id 는 건너뛰고 실제로 삭제된 id 만 돌려준다.
     *
     * @param ids    삭제할 안내문구 id 목록
     * @param editor 삭제 처리자 (없으면 기존 editor 유지)
     * @return 삭제된 안내문구 id 목록
     */
    Mono<List<String>> delete(List<String> ids, String editor);
}
