package com.example.demo.receiver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 수신자 (프론트 연동 객체). 안내문구 등록 화면의 "사용자 목록" 팝업 행.
 * <p>
 * DB 엔티티 {@link com.example.demo.receiver.entity.TbReceiver} 와는 {@code ReceiverConverters} 로 변환한다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Receiver {
    private String id;
    private String name;
    private String email;
    /** 알림 허용 여부 (Y/N) */
    private String recvYn;
}
