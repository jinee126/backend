package com.example.demo.board.repository;

import com.example.demo.board.entity.Post;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

/**
 * 게시판 리포지토리.
 * <p>
 * R2DBC 는 리액티브 페이징에서 {@code Page} 를 직접 반환하지 않으므로,
 * {@code findAllBy(Pageable)} 로 페이지 데이터를 가져오고 {@code count()} 로 전체 건수를
 * 별도 조회하여 서비스에서 조합한다.
 */
public interface PostRepository extends R2dbcRepository<Post, Long> {

    /** 정렬/limit/offset 을 {@link Pageable} 로부터 적용하여 한 페이지 분량을 조회한다. */
    Flux<Post> findAllBy(Pageable pageable);
}
