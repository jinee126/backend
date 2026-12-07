package com.example.demo.ann.service;

import com.example.demo.ann.models.AnnSendHistory;
import com.example.demo.ann.models.AnnSendHistoryConverters;
import com.example.demo.ann.repository.AnnSendHistoryRepository;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 안내문구 발송 이력(tb_ann_send_history) 조회 전용 서비스.
 * <p>
 * 화면/API 의 id 는 String, DB 엔티티의 id 는 Long 이다. 진입 시점에 한 번만 Long 으로 변환하고
 * 숫자가 아니면 400(INVALID_INPUT) 으로 응답한다. (AnnContentServiceImpl 과 동일한 규칙)
 */
@Service
@RequiredArgsConstructor
public class AnnSendHistoryServiceImpl implements AnnSendHistoryService {

    private final AnnSendHistoryRepository repository;
    private final AnnSendHistoryConverters converters;

    @Override
    public Mono<ApiPageResponse<AnnSendHistory>> gets(String keyword, int page, int size) {
        return Mono.defer(() -> {
            String like = (keyword == null || keyword.isBlank()) ? "%" : "%" + keyword + "%";
            long offset = (long) page * size;

            Mono<List<AnnSendHistory>> contentMono = repository.search(like, size, offset)
                    .map(converters::converts)
                    .collectList();
            Mono<Long> totalMono = repository.countSearch(like);

            return Mono.zip(contentMono, totalMono)
                    .map(tuple -> {
                        long totalElements = tuple.getT2();
                        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
                        boolean isLast = page >= totalPages - 1;
                        return ApiPageResponse.of(tuple.getT1(), totalElements, page, totalPages, page, isLast);
                    });
        });
    }

    @Override
    public Mono<AnnSendHistory> get(String id) {
        return Mono.defer(() -> repository.findById(toLong(id, "id"))
                .switchIfEmpty(Mono.error(new AnnException(ErrorCode.NOT_FOUND, "id=" + id)))
                .map(converters::converts));
    }

    /** String id → Long. 숫자가 아니면 400(INVALID_INPUT) */
    private static Long toLong(String value, String field) {
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new AnnException(ErrorCode.INVALID_INPUT, field + "=" + value);
        }
    }
}
