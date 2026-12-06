package com.example.demo.ann.models;

import com.example.demo.ann.entity.TbAnnReceiver;
import org.springframework.stereotype.Component;

@Component
public class AnnReceiverConverters {

    /** 등록: 모델 → 신규 엔티티 (create_date 는 DB 기본값) */
    public TbAnnReceiver converts(AnnReceiver origin) {
        TbAnnReceiver target = new TbAnnReceiver();
        target.setAnnId(Long.valueOf(origin.getAnnId()));
        target.setReceiverId(origin.getReceiverId());
        target.setCreator(origin.getCreator());

        return target;
    }
}
