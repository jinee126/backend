package com.example.demo.ann.repository;

import com.example.demo.ann.entity.TbAnnSendHistory;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AnnSendHistoryRepository extends R2dbcRepository<TbAnnSendHistory, Long> {

    /**
     * 발송 이력 목록 (최신순, 페이지네이션).
     * annId / receiverId / status 는 null 이면 조건에서 제외한다.
     */
    @Query("SELECT * FROM tb_ann_send_history "
            + "WHERE (:annId IS NULL OR ann_id = :annId) "
            + "AND (:receiverId IS NULL OR receiver_id = :receiverId) "
            + "AND (:status IS NULL OR status = :status) "
            + "ORDER BY id DESC LIMIT :size OFFSET :offset")
    Flux<TbAnnSendHistory> search(Long annId, Long receiverId, Integer status, int size, long offset);

    @Query("SELECT count(*) FROM tb_ann_send_history "
            + "WHERE (:annId IS NULL OR ann_id = :annId) "
            + "AND (:receiverId IS NULL OR receiver_id = :receiverId) "
            + "AND (:status IS NULL OR status = :status)")
    Mono<Long> countSearch(Long annId, Long receiverId, Integer status);
}
