package com.example.demo.receiver.repository;

import com.example.demo.receiver.entity.TbReceiver;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

/**
 * 수신자 리포지토리.
 */
public interface ReceiverRepository extends R2dbcRepository<TbReceiver, Long> {

    /** 사용자 목록 팝업용: 이름순 전체 조회 */
    Flux<TbReceiver> findAllByOrderByNameAsc();
}
