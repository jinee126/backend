package com.example.demo.ann.service;

import com.example.demo.ann.entity.TbAnnReceiver;
import com.example.demo.ann.models.AnnReceiver;
import com.example.demo.ann.models.AnnReceiverConverters;
import com.example.demo.ann.models.AnnReceiverResponse;
import com.example.demo.ann.repository.AnnReceiverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AnnReceiverServiceImpl implements AnnReceiverService {

    private final AnnReceiverRepository repository;
    private final AnnReceiverConverters converters;

    @Override
    public Flux<AnnReceiverResponse> getReceivers(String annId) {
        return repository.findReceiversByAnnId(Long.valueOf(annId));
    }

    @Override
    public Mono<Long> insertAll(String annId, Collection<Long> receiverIds, String creator) {
        if (receiverIds.isEmpty()) {
            return Mono.just(0L);
        }
        return repository.saveAll(receiverIds.stream()
                        .map(receiverId -> {
                            AnnReceiver annReceiver = new AnnReceiver();
                            annReceiver.setAnnId(annId);
                            annReceiver.setReceiverId(receiverId);
                            annReceiver.setCreator(creator);
                            return annReceiver;
                        })
                        .map(converters::converts)
                        .toList())
                .count();
    }

    @Override
    public Mono<Set<Long>> syncReceivers(String annId, Set<Long> receiverIds, String editor) {
        return repository.findAllByAnnId(Long.valueOf(annId))
                .map(TbAnnReceiver::getReceiverId)
                .collectList()
                .flatMap(existing -> {
                    Set<Long> toRemove = new LinkedHashSet<>(existing);
                    toRemove.removeAll(receiverIds);
                    Set<Long> toAdd = new LinkedHashSet<>(receiverIds);
                    existing.forEach(toAdd::remove);

                    Mono<Long> delete = toRemove.isEmpty()
                            ? Mono.just(0L)
                            : repository.deleteByAnnIdAndReceiverIdIn(Long.valueOf(annId), toRemove);
                    return delete
                            .then(insertAll(annId, toAdd, editor))
                            .thenReturn(toAdd);
                });
    }
}
