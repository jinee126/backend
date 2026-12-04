package com.example.demo.receiver.controller;

import com.example.demo.common.ApiResult;
import com.example.demo.receiver.dto.ReceiverResponse;
import com.example.demo.receiver.service.ReceiverService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 수신자 API.
 */
@RestController
public class ReceiverController {

    private final ReceiverService receiverService;

    public ReceiverController(ReceiverService receiverService) {
        this.receiverService = receiverService;
    }

    /**
     * 안내문구 등록 화면 "사용자 목록" 팝업용 수신자 전체 목록.
     * 예) GET /api/v1/receivers
     */
    @GetMapping("/api/v1/receivers")
    public Mono<ResponseEntity<ApiResult<List<ReceiverResponse>>>> getReceivers() {
        return receiverService.getReceivers()
                .map(ApiResult::success);
    }
}
