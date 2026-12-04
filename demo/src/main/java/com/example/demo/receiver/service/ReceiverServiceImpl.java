package com.example.demo.receiver.service;

import com.example.demo.receiver.converter.ReceiverConverters;
import com.example.demo.receiver.dto.ReceiverResponse;
import com.example.demo.receiver.repository.ReceiverRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ReceiverServiceImpl implements ReceiverService {

    private final ReceiverRepository receiverRepository;
    private final ReceiverConverters receiverConverters;

    public ReceiverServiceImpl(ReceiverRepository receiverRepository, ReceiverConverters receiverConverters) {
        this.receiverRepository = receiverRepository;
        this.receiverConverters = receiverConverters;
    }

    @Override
    public Mono<List<ReceiverResponse>> getReceivers() {
        return receiverRepository.findAllByOrderByNameAsc()
                .map(receiverConverters::converts)
                .collectList();
    }
}
