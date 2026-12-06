package com.example.demo.ann.repository;

import com.example.demo.ann.models.AnnReceiverResponse;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * tb_ann_receiver (안내문구 ↔ 수신자 매핑) 리포지토리.
 * <p>
 * PK 가 (ann_id, receiver_id) 복합키라 {@code R2dbcRepository}(단일 @Id 전제) 대신
 * {@link DatabaseClient} 로 SQL 을 직접 실행한다.
 */
@Repository
public class AnnReceiverRepository {

    private final DatabaseClient databaseClient;

    public AnnReceiverRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    /** 안내문구에 매핑된 수신자 ID 목록 */
    public Flux<Long> findReceiverIdsByAnnId(String annId) {
        return databaseClient.sql("SELECT receiver_id FROM tb_ann_receiver WHERE ann_id = :annId")
                .bind("annId", Long.valueOf(annId))
                .map(row -> row.get("receiver_id", Long.class))
                .all();
    }

    /**
     * 안내문구 상세용 대상 수신자 목록.
     * 최근 발송 상태 / 최근 발송 성공일 / 누적 발송 횟수는 tb_ann_send_history 에서 계산한다.
     */
    public Flux<AnnReceiverResponse> findReceiversByAnnId(String annId) {
        return databaseClient.sql("""
                        SELECT r.id, r.name, r.email, r.recv_yn,
                               (SELECT h.status FROM tb_ann_send_history h
                                 WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id
                                 ORDER BY h.id DESC LIMIT 1)                          AS status,
                               (SELECT MAX(h.send_date) FROM tb_ann_send_history h
                                 WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id
                                   AND h.status = 200)                                AS last_send_date,
                               (SELECT COUNT(*) FROM tb_ann_send_history h
                                 WHERE h.ann_id = ar.ann_id AND h.receiver_id = ar.receiver_id) AS send_count
                          FROM tb_ann_receiver ar
                          JOIN tb_receiver r ON r.id = ar.receiver_id
                         WHERE ar.ann_id = :annId
                         ORDER BY r.name
                        """)
                .bind("annId", Long.valueOf(annId))
                .map(row -> {
                    AnnReceiverResponse target = new AnnReceiverResponse();
                    target.setReceiverId(row.get("id", Long.class));
                    target.setName(row.get("name", String.class));
                    target.setEmail(row.get("email", String.class));
                    target.setRecvYn(row.get("recv_yn", String.class));
                    // SMALLINT / COUNT(*) 는 드라이버에 따라 Short / Long 등으로 오므로 Number 로 받는다.
                    Number status = (Number) row.get("status");
                    target.setStatus(status == null ? null : String.valueOf(status.intValue()));
                    target.setLastSendDate(row.get("last_send_date", LocalDateTime.class));
                    Number sendCount = (Number) row.get("send_count");
                    target.setSendCount(sendCount == null ? 0 : sendCount.intValue());
                    return target;
                })
                .all();
    }

    /** 수신자 매핑 추가 */
    public Mono<Long> insertAll(String annId, Collection<Long> receiverIds, String creator) {
        LocalDateTime now = LocalDateTime.now();
        return Flux.fromIterable(receiverIds)
                .concatMap(receiverId -> {
                    DatabaseClient.GenericExecuteSpec spec = databaseClient.sql("""
                                    INSERT INTO tb_ann_receiver (ann_id, receiver_id, creator, create_date)
                                    VALUES (:annId, :receiverId, :creator, :now)
                                    """)
                            .bind("annId", Long.valueOf(annId))
                            .bind("receiverId", receiverId)
                            .bind("now", now);
                    spec = creator != null ? spec.bind("creator", creator) : spec.bindNull("creator", String.class);
                    return spec.fetch().rowsUpdated();
                })
                .reduce(0L, Long::sum);
    }

    /** 수신자 매핑 제거 */
    public Mono<Long> deleteByAnnIdAndReceiverIds(String annId, Collection<Long> receiverIds) {
        if (receiverIds.isEmpty()) {
            return Mono.just(0L);
        }
        return databaseClient.sql("DELETE FROM tb_ann_receiver WHERE ann_id = :annId AND receiver_id IN (:receiverIds)")
                .bind("annId", Long.valueOf(annId))
                .bind("receiverIds", receiverIds)
                .fetch()
                .rowsUpdated();
    }
}
