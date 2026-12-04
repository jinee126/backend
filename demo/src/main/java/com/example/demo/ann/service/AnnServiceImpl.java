package com.example.demo.ann.service;

import com.example.demo.ann.converter.AnnConverters;
import com.example.demo.ann.dto.AnnListResponse;
import com.example.demo.ann.dto.AnnResponse;
import com.example.demo.ann.dto.AnnSaveRequest;
import com.example.demo.ann.entity.Ann;
import com.example.demo.ann.entity.AnnSendHistory;
import com.example.demo.ann.repository.AnnReceiverRepository;
import com.example.demo.ann.repository.AnnRepository;
import com.example.demo.ann.repository.AnnSendHistoryRepository;
import com.example.demo.common.ApiPageResponse;
import com.example.demo.common.ErrorCode;
import com.example.demo.receiver.repository.ReceiverRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 안내문구 등록/수정/조회 로직. (WebFlux/R2DBC)
 */
@Service
public class AnnServiceImpl implements AnnService {

    private static final int TITLE_MAX_LENGTH = 500;
    private static final int TYPE_MAX_LENGTH = 50;

    private final AnnRepository annRepository;
    private final AnnReceiverRepository annReceiverRepository;
    private final AnnSendHistoryRepository annSendHistoryRepository;
    private final ReceiverRepository receiverRepository;
    private final AnnConverters annConverters;

    public AnnServiceImpl(AnnRepository annRepository,
                          AnnReceiverRepository annReceiverRepository,
                          AnnSendHistoryRepository annSendHistoryRepository,
                          ReceiverRepository receiverRepository,
                          AnnConverters annConverters) {
        this.annRepository = annRepository;
        this.annReceiverRepository = annReceiverRepository;
        this.annSendHistoryRepository = annSendHistoryRepository;
        this.receiverRepository = receiverRepository;
        this.annConverters = annConverters;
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
    @Transactional
    public Mono<AnnResponse> createAnn(AnnSaveRequest request, String creator) {
        Set<Long> receiverIds = normalizeReceiverIds(request.getReceiverIds());
        return validate(request)
                .then(validateReceivers(receiverIds))
                .then(annRepository.save(new Ann(
                        request.getTitle().trim(), request.getType().trim(), request.getContent(), creator)))
                .flatMap(saved -> addReceivers(saved.getId(), receiverIds, creator).thenReturn(saved))
                .flatMap(this::toResponse);
    }

    @Override
    @Transactional
    public Mono<AnnResponse> updateAnn(Long annId, AnnSaveRequest request, String editor) {
        Set<Long> receiverIds = normalizeReceiverIds(request.getReceiverIds());
        return validate(request)
                .then(validateReceivers(receiverIds))
                .then(findAnn(annId))
                .flatMap(ann -> {
                    ann.update(request.getTitle().trim(), request.getType().trim(), request.getContent(), editor);
                    return annRepository.save(ann);
                })
                .flatMap(saved -> syncReceivers(saved.getId(), receiverIds, editor).thenReturn(saved))
                .flatMap(this::toResponse);
    }

    /**
     * 발송 대상 수신자를 추가한다.
     * <ol>
     *     <li>tb_ann_receiver 에 안내문구 ↔ 수신자 매핑(1:N) 저장</li>
     *     <li>tb_ann_send_history 에 수신자별 발송 대기(PENDING=100) 이력 생성</li>
     * </ol>
     */
    private Mono<Void> addReceivers(Long annId, Collection<Long> receiverIds, String requester) {
        if (receiverIds.isEmpty()) {
            return Mono.empty();
        }
        return annReceiverRepository.insertAll(annId, receiverIds, requester)
                .thenMany(annSendHistoryRepository.saveAll(receiverIds.stream()
                        .map(receiverId -> AnnSendHistory.pending(annId, receiverId, requester))
                        .toList()))
                .then();
    }

    /** 기존 매핑과 비교해 제거된 수신자는 삭제, 새로 선택된 수신자만 추가한다. */
    private Mono<Void> syncReceivers(Long annId, Set<Long> requested, String editor) {
        return annReceiverRepository.findReceiverIdsByAnnId(annId)
                .collectList()
                .flatMap(existing -> {
                    Set<Long> toRemove = new LinkedHashSet<>(existing);
                    toRemove.removeAll(requested);
                    Set<Long> toAdd = new LinkedHashSet<>(requested);
                    existing.forEach(toAdd::remove);
                    return annReceiverRepository.deleteByAnnIdAndReceiverIds(annId, toRemove)
                            .then(addReceivers(annId, toAdd, editor));
                })
                .then();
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

    /** 화면 필수값(제목*, 유형*) 및 본문/길이 검증 */
    private Mono<Void> validate(AnnSaveRequest request) {
        if (isBlank(request.getTitle())) {
            return invalid("제목은 필수입니다.");
        }
        if (request.getTitle().trim().length() > TITLE_MAX_LENGTH) {
            return invalid("제목은 " + TITLE_MAX_LENGTH + "자 이하여야 합니다.");
        }
        if (isBlank(request.getType())) {
            return invalid("유형은 필수입니다.");
        }
        if (request.getType().trim().length() > TYPE_MAX_LENGTH) {
            return invalid("유형은 " + TYPE_MAX_LENGTH + "자 이하여야 합니다.");
        }
        if (isBlank(request.getContent())) {
            return invalid("내용은 필수입니다.");
        }
        return Mono.empty();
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

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Mono<Void> invalid(String detail) {
        return Mono.error(new AnnException(ErrorCode.INVALID_INPUT, detail));
    }
}
