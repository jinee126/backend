package com.example.demo.receiver;

import com.example.demo.receiver.entity.Receiver;
import com.example.demo.receiver.repository.ReceiverRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 수신자 데모용 샘플 데이터 시더. ({@code BoardDataSeeder} 와 동일하게 비어 있을 때만 1회 시딩)
 */
@Component
public class ReceiverDataSeeder implements CommandLineRunner {

    private final ReceiverRepository receiverRepository;

    public ReceiverDataSeeder(ReceiverRepository receiverRepository) {
        this.receiverRepository = receiverRepository;
    }

    @Override
    public void run(String... args) {
        receiverRepository.count()
                .filter(count -> count == 0)
                .flatMapMany(count -> receiverRepository.saveAll(List.of(
                        new Receiver("홍길동", "hong@email.com", "Y", "system"),
                        new Receiver("아무개", "mg@email.com", "Y", "system"),
                        new Receiver("운영자", "oper@email.com", "Y", "system"))))
                .then()
                .block();
    }
}
