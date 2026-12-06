package com.example.demo.ann.repository;

import com.example.demo.ann.dto.AnnReceiverResponse;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * tb_ann_receiver (안내문구 ↔ 수신자 매핑) 리포지토리.
 * <p>
 * PK 가 (ann_id, receiver_id) 복합키라 Spring Data R2DBC 의 {@code R2dbcRepository}(단일 @Id 전제)로
 * 다루기 어려우므로 {@link DatabaseClient} 로 SQL 을 직접 실행한다.
 */
@Repository
public class AnnReceiverRepository {

    private final DatabaseClient databaseClient;

    public AnnReceiverRepository(DatabaseClient databaseClient) {
        this.databaseClient = databaseClient;
    }

    /** 안내문구에 매핑된 수신자 ID 목록 */
    public Flux<Long> findReceiverIdsByAnnId(Long annId) {
        return databaseClient.sql("SELECT receiver_id FROM tb_ann_receiver WHERE ann_id = :annId")
                .bind("annId", annId)
                .map(row -> row.get("receiver_id", Long.class))
                .all();
    }

    /** 안내문구 상세용: 매핑된 수신자 + 수신자 정보 + 최근 발송 상태 */
    public Flux<AnnReceiverResponse> findReceiversByAnnId(Long annId) {
        return databaseClient.sql("""
                        SELECT r.id, r.name, r.email, r.recv_yn,
                               ar.status, ar.last_send_date, ar.send_count
                          FROM tb_ann_receiver ar
                          JOIN tb_receiver r ON r.id = ar.receiver_id
                         WHERE ar.ann_id = :annId
                         ORDER BY r.name
                        """)
                .bind("annId", annId)
                .map(row -> new AnnReceiverResponse(
                        row.get("id", Long.class),
                        row.get("name", String.class),
                        row.get("email", String.class),
                        row.get("recv_yn", String.class),
                        row.get("status", String.class),
                        row.get("last_send_date", LocalDateTime.class),
                        row.get("send_count", Integer.class)))
                .all();
    }

    /** 수신자 매핑 추가. 발송 상태는 READY, 발송 횟수 0 으로 시작한다. */
    public Mono<Long> insertAll(Long annId, Collection<Long> receiverIds, String creator) {
        LocalDateTime now = LocalDateTime.now();
        return Flux.fromIterable(receiverIds)
                .concatMap(receiverId -> {
                    DatabaseClient.GenericExecuteSpec spec = databaseClient.sql("""
                                    INSERT INTO tb_ann_receiver
                                        (ann_id, receiver_id, status, send_count, creator, editor, create_date, update_date)
                                    VALUES (:annId, :receiverId, 'READY', 0, :creator, :creator, :now, :now)
                                    """)
                            .bind("annId", annId)
                            .bind("receiverId", receiverId)
                            .bind("now", now);
                    // creator 는 nullable (현재 등록자 정보 미수집)
                    spec = creator != null ? spec.bind("creator", creator) : spec.bindNull("creator", String.class);
                    return spec.fetch().rowsUpdated();
                })
                .reduce(0L, Long::sum);
    }

    /**
     * 발송 결과를 매핑에 반영한다. (최근 발송 상태, 최근 시도일, 성공 시 최근 발송일, 누적 시도 횟수 +1)
     *
     * @param status   SUCCESS / FAIL
     * @param sendDate 발송 성공일 (실패면 null → 기존 last_send_date 유지)
     */
    public Mono<Long> updateSendResult(Long annId, Long receiverId, String status,
                                       LocalDateTime attemptDate, LocalDateTime sendDate) {
        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql("""
                        UPDATE tb_ann_receiver
                           SET status = :status,
                               last_attempt_date = :attemptDate,
                               last_send_date = COALESCE(:sendDate, last_send_date),
                               send_count = send_count + 1,
                               update_date = :now
                         WHERE ann_id = :annId AND receiver_id = :receiverId
                        """)
                .bind("status", status)
                .bind("attemptDate", attemptDate)
                .bind("now", LocalDateTime.now())
                .bind("annId", annId)
                .bind("receiverId", receiverId);
        spec = sendDate != null ? spec.bind("sendDate", sendDate) : spec.bindNull("sendDate", LocalDateTime.class);
        return spec.fetch().rowsUpdated();
    }

    /** 수신자 매핑 제거 */
    public Mono<Long> deleteByAnnIdAndReceiverIds(Long annId, Collection<Long> receiverIds) {
        if (receiverIds.isEmpty()) {
            return Mono.just(0L);
        }
        return databaseClient.sql("DELETE FROM tb_ann_receiver WHERE ann_id = :annId AND receiver_id IN (:receiverIds)")
                .bind("annId", annId)
                .bind("receiverIds", receiverIds)
                .fetch()
                .rowsUpdated();
    }
}
