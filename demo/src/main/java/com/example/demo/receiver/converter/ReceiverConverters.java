package com.example.demo.receiver.converter;

import com.example.demo.receiver.dto.Receiver;
import com.example.demo.receiver.entity.TbReceiver;
import org.springframework.stereotype.Component;

/**
 * 수신자 도메인 변환 모음. ({@code PostConverters} 컨벤션 동일)
 */
@Component
public class ReceiverConverters {

    /** 엔티티 → 프론트 객체 */
    public Receiver converts(TbReceiver origin) {
        Receiver target = new Receiver();
        target.setId(String.valueOf(origin.getId()));
        target.setName(origin.getName());
        target.setEmail(origin.getEmail());
        target.setRecvYn(origin.getRecvYn());
        return target;
    }
}
