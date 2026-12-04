package com.example.demo.receiver.service;

import com.example.demo.receiver.dto.ReceiverResponse;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 수신자 조회 서비스 계약. 구현체는 {@link ReceiverServiceImpl} 참고.
 */
public interface ReceiverService {

    /** 사용자 목록 팝업용 전체 수신자 목록 (이름순) */
    Mono<List<ReceiverResponse>> getReceivers();
}
