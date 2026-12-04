package com.example.demo.ann.repository;

import com.example.demo.ann.entity.AnnSendHistory;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

/**
 * 안내문구 발송 이력 리포지토리.
 */
public interface AnnSendHistoryRepository extends R2dbcRepository<AnnSendHistory, Long> {

    Flux<AnnSendHistory> findAllByAnnIdOrderByIdDesc(Long annId);
}
