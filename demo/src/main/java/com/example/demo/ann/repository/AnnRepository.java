package com.example.demo.ann.repository;

import com.example.demo.ann.entity.Ann;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 안내문구 리포지토리. (페이징 방식은 {@code PostRepository} 와 동일)
 */
public interface AnnRepository extends R2dbcRepository<Ann, Long> {

    /** 삭제되지 않은(disable=false) 안내문구 한 페이지 조회 */
    Flux<Ann> findAllByDisableFalse(Pageable pageable);

    Mono<Long> countByDisableFalse();

    Mono<Ann> findByIdAndDisableFalse(Long id);
}
