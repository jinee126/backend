package com.example.demo.receiver.converter;

import com.example.demo.receiver.dto.ReceiverResponse;
import com.example.demo.receiver.entity.Receiver;
import org.springframework.stereotype.Component;

/**
 * 수신자 도메인 변환 모음. ({@code PostConverters} 컨벤션 동일)
 */
@Component
public class ReceiverConverters {

    public ReceiverResponse converts(Receiver origin) {
        ReceiverResponse target = new ReceiverResponse();
        target.setId(String.valueOf(origin.getId()));
        target.setName(origin.getName());
        target.setEmail(origin.getEmail());
        target.setRecvYn(origin.getRecvYn());
        return target;
    }
}
