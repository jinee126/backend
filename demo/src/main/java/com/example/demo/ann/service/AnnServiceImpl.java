package com.example.demo.ann.service;

import com.example.demo.ann.converter.AnnConverters;
import com.example.demo.ann.dto.AnnListResponse;
import com.example.demo.ann.dto.AnnResponse;
import com.example.demo.ann.dto.AnnSaveRequest;
import com.example.demo.ann.entity.Ann;
import com.example.demo.ann.repository.AnnReceiverRepository;
import com.example.demo.ann.repository.AnnRepository;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ErrorCode;
import com.example.demo.receiver.repository.ReceiverRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 안내문구 등록/수정/조회 로직. (WebFlux/R2DBC)
 * <p>
 * 등록/수정은 두 단계로 나뉜다.
 * <ol>
 *     <li>DB 저장 (tb_ann, tb_ann_receiver) - 하나의 트랜잭션</li>
 *     <li>커밋 후 메일 발송 및 발송 이력 저장 ({@link AnnSendService})</li>
 * </ol>
 * 외부 HTTP 호출을 트랜잭션 밖에서 하므로, DB 저장이 롤백됐는데 메일만 나가는 일이 없고
 * 메일 API 가 느려도 DB 커넥션/락을 오래 잡지 않는다.
 */
@Service
public class AnnServiceImpl implements AnnService {

    private final AnnRepository annRepository;
    private final AnnReceiverRepository annReceiverRepository;
    private final ReceiverRepository receiverRepository;
    private final AnnSendService annSendService;
    private final AnnConverters annConverters;
    private final TransactionalOperator transactionalOperator;

    public AnnServiceImpl(AnnRepository annRepository,
                          AnnReceiverRepository annReceiverRepository,
                          ReceiverRepository receiverRepository,
                          AnnSendService annSendService,
                          AnnConverters annConverters,
                          ReactiveTransactionManager transactionManager) {
        this.annRepository = annRepository;
        this.annReceiverRepository = annReceiverRepository;
        this.receiverRepository = receiverRepository;
        this.annSendService = annSendService;
        this.annConverters = annConverters;
        this.transactionalOperator = TransactionalOperator.create(transactionManager);
    }

    @Override
    public Mono<ApiPageResponse<AnnListResponse>> getAnns(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createDate"));

        Mono<List<AnnListResponse>> contentMono = annRepository.findAllByDisableFalse(pageable)
                .map(annConverters::convertsToList)
                .collectList();
        Mono<Long> totalMono = annRepository.countByDisableFalse();

        return Mono.zip(contentMono, totalMono)
                .map(tuple -> {
                    List<AnnListResponse> content = tuple.getT1();
                    long totalElements = tuple.getT2();
                    int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
                    boolean isLast = page >= totalPages - 1;
                    return ApiPageResponse.of(content, totalElements, page, totalPages, page, isLast);
                });
    }

    @Override
    public Mono<AnnResponse> getAnn(Long annId) {
        return findAnn(annId).flatMap(this::toResponse);
    }

    @Override
    public Mono<AnnResponse> createAnn(AnnSaveRequest request) {
        String creator = request.getCreator();
        Set<Long> receiverIds = normalizeReceiverIds(request.getReceiverIds());

        // 1) DB 저장 (트랜잭션): tb_ann + tb_ann_receiver(1:N)
        Mono<Ann> saveTx = validateReceivers(receiverIds)
                .then(Mono.defer(() -> annRepository.save(new Ann(
                        request.getTitle(), request.getType(), request.getContent(), creator))))
                .flatMap(saved -> annReceiverRepository.insertAll(saved.getId(), receiverIds, creator)
                        .thenReturn(saved))
                .as(transactionalOperator::transactional);

        // 2) 커밋 후 전체 수신자에게 메일 발송 → 발송 이력 저장
        return saveTx
                .flatMap(saved -> annSendService.send(saved, receiverIds, creator).thenReturn(saved))
                .flatMap(this::toResponse);
    }

    @Override
    public Mono<AnnResponse> updateAnn(Long annId, AnnSaveRequest request) {
        String editor = request.getCreator();
        Set<Long> receiverIds = normalizeReceiverIds(request.getReceiverIds());

        // 1) DB 저장 (트랜잭션): tb_ann 갱신 + 수신자 변경분 반영
        Mono<SavedAnn> saveTx = validateReceivers(receiverIds)
                .then(Mono.defer(() -> findAnn(annId)))
                .flatMap(ann -> {
                    ann.update(request.getTitle(), request.getType(), request.getContent(), editor);
                    return annRepository.save(ann);
                })
                .flatMap(saved -> syncReceivers(saved.getId(), receiverIds, editor)
                        .map(added -> new SavedAnn(saved, added)))
                .as(transactionalOperator::transactional);

        // 2) 커밋 후 새로 추가된 수신자에게만 메일 발송 → 발송 이력 저장
        return saveTx
                .flatMap(result -> annSendService.send(result.ann(), result.addedReceiverIds(), editor)
                        .thenReturn(result.ann()))
                .flatMap(this::toResponse);
    }

    /** 수정 트랜잭션 결과: 저장된 안내문구 + 새로 추가된 수신자 ID */
    private record SavedAnn(Ann ann, Set<Long> addedReceiverIds) {
    }

    /**
     * 기존 매핑과 비교해 제거된 수신자는 삭제, 새로 선택된 수신자만 추가한다.
     *
     * @return 새로 추가된 수신자 ID (메일 발송 대상)
     */
    private Mono<Set<Long>> syncReceivers(Long annId, Set<Long> requested, String editor) {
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

    private Mono<Ann> findAnn(Long annId) {
        return annRepository.findByIdAndDisableFalse(annId)
                .switchIfEmpty(Mono.error(new AnnException(
                        ErrorCode.ANN_NOT_FOUND, "annId=" + annId)));
    }

    private Mono<AnnResponse> toResponse(Ann ann) {
        return annReceiverRepository.findReceiversByAnnId(ann.getId())
                .collectList()
                .map(receivers -> annConverters.converts(ann, receivers));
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
