package com.example.demo.ann.models;

import com.example.demo.ann.entity.AnnSendStatus;
import com.example.demo.ann.entity.TbAnnSendHistory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class AnnSendHistoryConverters {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 발송 이력 엔티티 → 조회 응답 모델 */
    public AnnSendHistory converts(TbAnnSendHistory origin) {
        AnnSendHistory target = new AnnSendHistory();
        target.setId(origin.getId());
        target.setAnnId(origin.getAnnId());
        target.setReceiverId(origin.getReceiverId());
        target.setStatus(origin.getStatus());
        target.setStatusLabel(toStatusLabel(origin.getStatus()));
        target.setErrorMessage(origin.getErrorMessage());
        target.setAttemptDate(format(origin.getAttemptDate()));
        target.setSendDate(format(origin.getSendDate()));
        target.setCreator(origin.getCreator());
        target.setCreateDate(format(origin.getCreateDate()));
        return target;
    }

    /** 상태 코드 → 라벨. 정의되지 않은 코드는 null 로 둔다. */
    private static String toStatusLabel(int code) {
        try {
            return AnnSendStatus.fromCode((short) code).name();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_FORMAT);
    }
}
