package com.example.demo.ann.service;

import com.example.demo.ann.entity.TbAnnContent;
import com.example.demo.ann.models.AnnContent;
import com.example.demo.ann.models.AnnContentConverters;
import com.example.demo.ann.models.AnnContentReponse;
import com.example.demo.ann.models.AnnContentRequest;
import com.example.demo.ann.repository.AnnContentRepository;
import com.example.demo.ann.repository.AnnReceiverRepository;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ErrorCode;
import com.example.demo.receiver.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 안내문구 등록/수정/조회.
 * <p>
 * 화면/API 의 id 는 String, DB 엔티티의 id 는 Long 이다.
 * String → Long 변환은 이 클래스의 진입 시점에 한 번만 하고({@link #toLong}), 숫자가 아니면 400 으로 응답한다.
 * 그 아래 서비스(AnnReceiverService, AnnSendService)는 Long 만 다룬다.
 * <p>
 * 등록/수정은 두 단계로 나뉜다.
 * <ol>
 *     <li>DB 저장 (tb_ann_content, tb_ann_receiver) - 하나의 트랜잭션</li>
 *     <li>커밋 후 메일 발송 및 발송 이력 저장 ({@link AnnSendService})</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class AnnContentServiceImpl implements AnnContentService {

    private final AnnContentRepository repository;
    private final AnnReceiverRepository annReceiverRepository;
    private final AnnReceiverService annReceiverService;
    private final ReceiverRepository receiverRepository;
    private final AnnSendService annSendService;
    private final AnnContentConverters converters;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<String> create(AnnContentRequest req) {
        return Mono.defer(() -> {
            String creator = req.getCreator();
            Set<Long> receiverIds = toReceiverIds(req.getReceiverIds());

            // 1) DB 저장 (트랜잭션): tb_ann_content + tb_ann_receiver(1:N)
            Mono<TbAnnContent> saveTx = validateReceivers(receiverIds)
                    .then(Mono.defer(() -> repository.save(converters.converts(req))))
                    .flatMap(saved -> annReceiverService.insertAll(saved.getId(), receiverIds, creator)
                            .thenReturn(saved))
                    .as(transactionalOperator::transactional);

            // 2) 커밋 후 전체 수신자에게 메일 발송 → 발송 이력 저장
            return saveTx
                    .flatMap(saved -> annSendService.send(saved, receiverIds, creator)
                            .thenReturn(String.valueOf(saved.getId())));
        });
    }

    @Override
    public Mono<ApiPageResponse<AnnContent>> gets(String keyword, int page, int size) {
        String like = (keyword == null || keyword.isBlank()) ? "%" : "%" + keyword + "%";
        long offset = (long) page * size;

        Mono<List<AnnContent>> contentMono = repository.findAllByDisable(like, size, offset)
                .map(converters::converts)
                .collectList()
                .flatMap(this::fillReceiverCounts);
        Mono<Long> totalMono = repository.countAllByDisableAndKeyword(like);

        return Mono.zip(contentMono, totalMono)
                .map(tuple -> {
                    long totalElements = tuple.getT2();
                    int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
                    boolean isLast = page >= totalPages - 1;
                    return ApiPageResponse.of(tuple.getT1(), totalElements, page, totalPages, page, isLast);
                });
    }

    /** 목록 각 항목에 tb_ann_receiver 대상 수신자 수를 채운다. (ann_id 들을 한 번에 집계) */
    private Mono<List<AnnContent>> fillReceiverCounts(List<AnnContent> contents) {
        if (contents.isEmpty()) {
            return Mono.just(contents);
        }
        List<Long> annIds = contents.stream()
                .map(AnnContent::getId)
                .toList();
        return annReceiverRepository.countGroupByAnnId(annIds)
                .collectMap(AnnContent::getId, AnnContent::getReceiverCount)
                .map(countMap -> {
                    contents.forEach(c -> c.setReceiverCount(countMap.getOrDefault(c.getId(), 0)));
                    return contents;
                });
    }

    @Override
    public Mono<AnnContentReponse> get(String id) {
        return Mono.defer(() -> findAnn(toLong(id, "id")))
                .flatMap(ann -> annReceiverService.getReceivers(ann.getId())
                        .collectList()
                        .map(receivers -> converters.converts(ann, receivers)));
    }

    @Override
    public Mono<String> update(String id, AnnContentRequest req) {
        return Mono.defer(() -> {
            Long annId = toLong(id, "id");
            String editor = req.getEditor() != null ? req.getEditor() : req.getCreator();
            Set<Long> receiverIds = toReceiverIds(req.getReceiverIds());

            // 1) DB 저장 (트랜잭션): tb_ann_content 갱신 + 수신자 변경분 반영
            Mono<SavedAnn> saveTx = validateReceivers(receiverIds)
                    .then(Mono.defer(() -> findAnn(annId)))
                    .flatMap(ann -> repository.save(converters.converts(ann, req)))
                    .flatMap(saved -> annReceiverService.syncReceivers(saved.getId(), receiverIds, editor)
                            .map(added -> new SavedAnn(saved, added)))
                    .as(transactionalOperator::transactional);

            // 2) 커밋 후 새로 추가된 수신자에게만 메일 발송 → 발송 이력 저장
            return saveTx
                    .flatMap(result -> annSendService.send(result.ann(), result.addedReceiverIds(), editor)
                            .thenReturn(String.valueOf(result.ann().getId())));
        });
    }

    @Override
    public Mono<List<String>> delete(List<String> ids, String editor) {
        return Mono.defer(() -> {
            Set<Long> annIds = toAnnIds(ids);
            if (annIds.isEmpty()) {
                return Mono.error(new AnnException(ErrorCode.INVALID_INPUT, "ids"));
            }

            // 요청한 id 를 하나의 트랜잭션에서 순서대로 disable = true 로 바꾼다.
            // 없는(이미 삭제됐거나 존재하지 않는) id 는 건너뛰고, 실제로 삭제된 id 만 반환한다.
            return Flux.fromIterable(annIds)
                    .concatMap(annId -> repository.findByIdAndDisableFalse(annId)
                            .flatMap(ann -> repository.save(converters.disable(ann, editor)))
                            .map(saved -> String.valueOf(saved.getId())))
                    .collectList()
                    .as(transactionalOperator::transactional);
        });
    }

    /** 수정 트랜잭션 결과: 저장된 안내문구 + 새로 추가된 수신자 ID */
    private record SavedAnn(TbAnnContent ann, Set<Long> addedReceiverIds) {
    }

    private Mono<TbAnnContent> findAnn(Long id) {
        return repository.findByIdAndDisableFalse(id)
                .switchIfEmpty(Mono.error(new AnnException(ErrorCode.ANN_NOT_FOUND, "id=" + id)));
    }

    /** 요청한 수신자 ID 가 모두 tb_receiver 에 존재하는지 확인한다. */
    private Mono<Void> validateReceivers(Set<Long> receiverIds) {
        if (receiverIds.isEmpty()) {
            return Mono.empty();
        }
        return receiverRepository.findAllById(receiverIds)
                .map(r -> r.getId())
                .collectList()
                .flatMap(found -> {
                    Set<Long> missing = new LinkedHashSet<>(receiverIds);
                    found.forEach(missing::remove);
                    return missing.isEmpty()
                            ? Mono.<Void>empty()
                            : Mono.error(new AnnException(ErrorCode.ANN_RECEIVER_NOT_FOUND, "receiverIds=" + missing));
                });
    }

    /** 화면에서 온 수신자 ID(String) 목록 → 중복/빈 값 제거 후 Long 집합 */
    private static Set<Long> toReceiverIds(List<String> receiverIds) {
        return toLongSet(receiverIds, "receiverIds");
    }

    /** 화면에서 온 안내문구 ID(String) 목록 → 중복/빈 값 제거 후 Long 집합 */
    private static Set<Long> toAnnIds(List<String> ids) {
        return toLongSet(ids, "ids");
    }

    /** String id 목록 → 중복/빈 값 제거 후 Long 집합 (숫자가 아니면 400) */
    private static Set<Long> toLongSet(List<String> values, String field) {
        Set<Long> result = new LinkedHashSet<>();
        if (values != null) {
            values.stream()
                    .filter(Objects::nonNull)
                    .filter(value -> !value.isBlank())
                    .map(value -> toLong(value, field))
                    .forEach(result::add);
        }
        return result;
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
