package com.example.demo.ann.service;

import com.example.demo.ann.entity.AnnSendStatus;
import com.example.demo.ann.entity.TbAnnContent;
import com.example.demo.ann.entity.TbAnnSendHistory;
import com.example.demo.ann.repository.AnnSendHistoryRepository;
import com.example.demo.mail.MailClient;
import com.example.demo.mail.MailSendRequest;
import com.example.demo.mail.MailSendResult;
import com.example.demo.receiver.entity.Receiver;
import com.example.demo.receiver.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * 수신자별로 메일 REST API 를 호출하고, 응답을 받은 뒤 tb_ann_send_history 에
 * 성공(200) / 실패(500) 이력을 1행씩 저장한다. 한 명이 실패해도 나머지는 계속 발송한다.
 */
@Service
@RequiredArgsConstructor
public class AnnSendServiceImpl implements AnnSendService {

    /** 메일 API 동시 호출 수 */
    private static final int SEND_CONCURRENCY = 5;

    private final MailClient mailClient;
    private final ReceiverRepository receiverRepository;
    private final AnnSendHistoryRepository annSendHistoryRepository;

    @Override
    public Mono<Void> send(TbAnnContent ann, Collection<Long> receiverIds, String requester) {
        if (receiverIds.isEmpty()) {
            return Mono.empty();
        }
        return receiverRepository.findAllById(receiverIds)
                .flatMap(receiver -> sendOne(ann, receiver, requester), SEND_CONCURRENCY)
                .then();
    }

    private Mono<Void> sendOne(TbAnnContent ann, Receiver receiver, String requester) {
        LocalDateTime attemptDate = LocalDateTime.now();
        MailSendRequest request = new MailSendRequest(
                receiver.getEmail(), receiver.getName(), ann.getTitle(), ann.getContents());

        return mailClient.send(request)
                .flatMap(result -> annSendHistoryRepository.save(
                        toHistory(ann.getId(), receiver.getId(), requester, attemptDate, result)))
                .then();
    }

    private TbAnnSendHistory toHistory(String annId, Long receiverId, String requester,
                                       LocalDateTime attemptDate, MailSendResult result) {
        return TbAnnSendHistory.builder()
                .annId(annId)
                .receiverId(String.valueOf(receiverId))
                .status((result.success() ? AnnSendStatus.SUCCESS : AnnSendStatus.FAIL).getCode())
                .errorMessage(result.errorMessage())
                .attemptDate(attemptDate)
                .sendDate(result.success() ? LocalDateTime.now() : null)
                .creator(requester)
                .createDate(LocalDateTime.now())
                .build();
    }
}
