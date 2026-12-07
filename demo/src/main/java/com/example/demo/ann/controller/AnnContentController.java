package com.example.demo.ann.controller;

import com.example.demo.ann.models.AnnContent;
import com.example.demo.ann.models.AnnContentReponse;
import com.example.demo.ann.models.AnnContentRequest;
import com.example.demo.ann.service.AnnContentService;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ApiResult;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ann/content")
public class AnnContentController {

    private final AnnContentService service;

    /** 안내문구 등록 → 생성된 id */
    @PostMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<String>>> create(@RequestBody AnnContentRequest req) {
        return service.create(req).map(ApiResult::success);
    }

    /** 안내문구 목록 (제목 검색, 페이지네이션) */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<ApiPageResponse<AnnContent>>>> gets(@RequestParam(required = false) String keyword,
                                                                            @RequestParam(defaultValue = "0") int page,
                                                                            @RequestParam(defaultValue = "10") int size) {
        return service.gets(keyword, page, size).map(ApiResult::success);
    }

    /** 안내문구 상세 (대상 수신자 포함) */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<AnnContentReponse>>> get(@PathVariable("id") String id) {
        return service.get(id).map(ApiResult::success);
    }

    /** 안내문구 수정 → 수정된 id */
    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<String>>> update(@PathVariable("id") String id,
                                                          @RequestBody AnnContentRequest req) {
        return service.update(id, req).map(ApiResult::success);
    }

    /** 안내문구 삭제 (여러 건 소프트 삭제: disable = true) → 삭제된 id 목록 */
    @DeleteMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ApiResult<List<String>>>> delete(@RequestBody List<String> ids,
                                                                @RequestParam(required = false) String editor) {
        return service.delete(ids, editor).map(ApiResult::success);
    }
}
