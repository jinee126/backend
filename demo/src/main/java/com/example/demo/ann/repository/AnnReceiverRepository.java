package com.example.demo.ann.repository;

import com.example.demo.ann.entity.TbAnnReceiver;
import com.example.demo.ann.models.AnnContent;
import com.example.demo.ann.models.AnnReceiverResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface AnnReceiverRepository extends R2dbcRepository<TbAnnReceiver, Long> {

    Flux<TbAnnReceiver> findAllByAnnId(Long annId);

    Mono<Long> deleteByAnnIdAndReceiverIdIn(Long annId, Collection<Long> receiverIds);

    /**
     * 안내문구 상세용 대상 수신자 목록.
     * 최근 발송 상태 / 최근 발송 성공일 / 누적 발송 횟수는 tb_ann_send_history 에서 계산한다.
     */
    @Query("""
            SELECT r.id AS receiver_id, r.name, r.email, r.recv_yn,
                   (SELECT h.status FROM tb_ann_send_history h
                     WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id
                     ORDER BY h.id DESC LIMIT 1)                                     AS status,
                   (SELECT MAX(h.send_date) FROM tb_ann_send_history h
                     WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id
                       AND h.status = 200)                                           AS last_send_date,
                   (SELECT COUNT(*) FROM tb_ann_send_history h
                     WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id)  AS send_count
              FROM tb_ann_receiver ar
              JOIN tb_receiver r ON r.id = ar.receiver_id
             WHERE ar.ann_id = :annId
             ORDER BY r.name
            """)
    Flux<AnnReceiverResponse> findReceiversByAnnId(Long annId);

    /**
     * 안내문구 목록용: ann_id 들의 대상 수신자 수를 한 번에 집계한다.
     * ann_id 를 id 에 매핑하고 나머지 필드는 비어 있다.
     */
    @Query("SELECT ann_id AS id, COUNT(*) AS receiver_count FROM tb_ann_receiver "
            + "WHERE ann_id IN (:annIds) GROUP BY ann_id")
    Flux<AnnContent> countGroupByAnnId(Collection<Long> annIds);
}
