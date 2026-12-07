package com.example.demo.ann.repository;

import com.example.demo.ann.entity.TbAnnSendHistory;
import com.example.demo.ann.models.AnnSendHistoryRow;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AnnSendHistoryRepository extends R2dbcRepository<TbAnnSendHistory, Long> {

    /**
     * 발송 이력 목록 (최신순, 페이지네이션).
     * <p>
     * tb_ann_content(disable = false) 와 조인하므로 삭제된 안내문구의 이력은 제외된다.
     * keyword 는 안내문구 제목 또는 수신자 이름에 걸리면 매칭된다. (없으면 '%' 로 전체)
     */
    @Query("SELECT h.id, h.ann_id, h.receiver_id, h.status, h.error_message, "
            + "h.attempt_date, h.send_date, h.creator, h.create_date, "
            + "c.title AS ann_title, r.name AS receiver_name "
            + "FROM tb_ann_send_history h "
            + "JOIN tb_ann_content c ON c.id = h.ann_id AND c.disable = false "
            + "LEFT JOIN tb_receiver r ON r.id = h.receiver_id "
            + "WHERE c.title LIKE :keyword OR r.name LIKE :keyword "
            + "ORDER BY h.id DESC LIMIT :size OFFSET :offset")
    Flux<AnnSendHistoryRow> search(String keyword, int size, long offset);

    @Query("SELECT count(*) "
            + "FROM tb_ann_send_history h "
            + "JOIN tb_ann_content c ON c.id = h.ann_id AND c.disable = false "
            + "LEFT JOIN tb_receiver r ON r.id = h.receiver_id "
            + "WHERE c.title LIKE :keyword OR r.name LIKE :keyword")
    Mono<Long> countSearch(String keyword);
}
