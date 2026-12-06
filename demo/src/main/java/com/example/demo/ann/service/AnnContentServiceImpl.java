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
import org.springframework.stereotype.Service;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 안내문구 등록/수정/조회.
 * <p>
 * 등록/수정은 두 단계로 나뉜다.
 * <ol>
 *     <li>DB 저장 (tb_ann_content, tb_ann_receiver) - 하나의 트랜잭션</li>
 *     <li>커밋 후 메일 발송 및 발송 이력 저장 ({@link AnnSendService})</li>
 * </ol>
 */
@Service
public class AnnContentServiceImpl implements AnnContentService {

    private final AnnContentRepository repository;
    private final AnnReceiverRepository annReceiverRepository;
    private final ReceiverRepository receiverRepository;
    private final AnnSendService annSendService;
    private final AnnContentConverters converters;
    private final TransactionalOperator transactionalOperator;

    public AnnContentServiceImpl(AnnContentRepository repository,
                                 AnnReceiverRepository annReceiverRepository,
                                 ReceiverRepository receiverRepository,
                                 AnnSendService annSendService,
                                 AnnContentConverters converters,
                                 ReactiveTransactionManager transactionManager) {
        this.repository = repository;
        this.annReceiverRepository = annReceiverRepository;
        this.receiverRepository = receiverRepository;
        this.annSendService = annSendService;
        this.converters = converters;
        this.transactionalOperator = TransactionalOperator.create(transactionManager);
    }

    @Override
    public Mono<String> create(AnnContentRequest req) {
        String creator = req.getCreator();
        Set<Long> receiverIds = normalizeReceiverIds(req.getReceiverIds());

        // 1) DB 저장 (트랜잭션): tb_ann_content + tb_ann_receiver(1:N)
        Mono<TbAnnContent> saveTx = validateReceivers(receiverIds)
                .then(Mono.defer(() -> repository.save(converters.converts(req))))
                .flatMap(saved -> annReceiverRepository.insertAll(saved.getId(), receiverIds, creator)
                        .thenReturn(saved))
                .as(transactionalOperator::transactional);

        // 2) 커밋 후 전체 수신자에게 메일 발송 → 발송 이력 저장
        return saveTx
                .flatMap(saved -> annSendService.send(saved, receiverIds, creator).thenReturn(saved.getId()));
    }

    @Override
    public Mono<ApiPageResponse<AnnContent>> gets(String keyword, int page, int size) {
        String like = (keyword == null || keyword.isBlank()) ? "%" : "%" + keyword + "%";
        long offset = (long) page * size;

        Mono<List<AnnContent>> contentMono = repository.findAllByDisable(like, size, offset)
                .map(converters::converts)
                .collectList();
        Mono<Long> totalMono = repository.countAllByDisableAndKeyword(like);

        return Mono.zip(contentMono, totalMono)
                .map(tuple -> {
                    long totalElements = tuple.getT2();
                    int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
                    boolean isLast = page >= totalPages - 1;
                    return ApiPageResponse.of(tuple.getT1(), totalElements, page, totalPages, page, isLast);
                });
    }

    @Override
    public Mono<AnnContentReponse> get(String id) {
        return findAnn(id)
                .flatMap(ann -> annReceiverRepository.findReceiversByAnnId(ann.getId())
                        .collectList()
                        .map(receivers -> converters.converts(ann, receivers)));
    }

    @Override
    public Mono<String> update(String id, AnnContentRequest req) {
        String editor = req.getEditor() != null ? req.getEditor() : req.getCreator();
        Set<Long> receiverIds = normalizeReceiverIds(req.getReceiverIds());

        // 1) DB 저장 (트랜잭션): tb_ann_content 갱신 + 수신자 변경분 반영
        Mono<SavedAnn> saveTx = validateReceivers(receiverIds)
                .then(Mono.defer(() -> findAnn(id)))
                .flatMap(ann -> repository.save(converters.converts(ann, req)))
                .flatMap(saved -> syncReceivers(saved.getId(), receiverIds, editor)
                        .map(added -> new SavedAnn(saved, added)))
                .as(transactionalOperator::transactional);

        // 2) 커밋 후 새로 추가된 수신자에게만 메일 발송 → 발송 이력 저장
        return saveTx
                .flatMap(result -> annSendService.send(result.ann(), result.addedReceiverIds(), editor)
                        .thenReturn(result.ann().getId()));
    }

    /** 수정 트랜잭션 결과: 저장된 안내문구 + 새로 추가된 수신자 ID */
    private record SavedAnn(TbAnnContent ann, Set<Long> addedReceiverIds) {
    }

    /**
     * 기존 매핑과 비교해 제거된 수신자는 삭제, 새로 선택된 수신자만 추가한다.
     *
     * @return 새로 추가된 수신자 ID (메일 발송 대상)
     */
    private Mono<Set<Long>> syncReceivers(String annId, Set<Long> requested, String editor) {
        return annReceiverRepository.findReceiverIdsByAnnId(annId)
                .collectList()
                .flatMap(existing -> {
                    Set<Long> toRemove = new LinkedHashSet<>(existing);
                    toRemove.removeAll(requested);
                    Set<Long> toAdd = new LinkedHashSet<>(requested);
                    existing.forEach(toAdd::remove);
                    return annReceiverRepository.deleteByAnnIdAndReceiverIds(annId, toRemove)
                            .then(annReceiverRepository.insertAll(annId, toAdd, editor))
                            .thenReturn(toAdd);
                });
    }

    private Mono<TbAnnContent> findAnn(String id) {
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

    private static Set<Long> normalizeReceiverIds(List<Long> receiverIds) {
        Set<Long> result = new LinkedHashSet<>();
        if (receiverIds != null) {
            receiverIds.stream().filter(Objects::nonNull).forEach(result::add);
        }
        return result;
    }
}
