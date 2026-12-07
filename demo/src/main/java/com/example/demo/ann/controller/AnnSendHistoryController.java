package com.example.demo.ann.controller;

import com.example.demo.ann.models.AnnSendHistory;
import com.example.demo.ann.service.AnnSendHistoryService;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * 안내문구 발송 이력(tb_ann_send_history) 조회 API.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ann/send-history")
public class AnnSendHistoryController {

    private final AnnSendHistoryService service;

    /**
     * 발송 이력 목록 (최신순, 페이지네이션).
     * keyword 로 안내문구 제목 또는 수신자 이름을 검색한다.
     * 삭제된 안내문구(disable = true)의 이력은 제외된다.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<ApiPageResponse<AnnSendHistory>>>> gets(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.gets(keyword, page, size).map(ApiResult::success);
    }

    /** 발송 이력 단건 조회 */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<AnnSendHistory>>> get(@PathVariable("id") String id) {
        return service.get(id).map(ApiResult::success);
    }
}
