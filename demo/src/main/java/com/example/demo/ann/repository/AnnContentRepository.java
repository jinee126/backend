package com.example.demo.ann.repository;

import com.example.demo.ann.entity.TbAnnContent;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AnnContentRepository extends R2dbcRepository<TbAnnContent, String> {

    @Query("SELECT * FROM tb_ann_content WHERE disable = false AND title LIKE :keyword "
            + "ORDER BY create_date DESC LIMIT :size OFFSET :offset")
    Flux<TbAnnContent> findAllByDisable(String keyword, int size, long offset);

    @Query("SELECT count(*) FROM tb_ann_content WHERE disable = false AND title LIKE :keyword")
    Mono<Long> countAllByDisableAndKeyword(String keyword);

    @Query("SELECT * FROM tb_ann_content WHERE id = :id AND disable = false")
    Mono<TbAnnContent> findByIdAndDisableFalse(String id);
}
