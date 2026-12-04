package com.example.demo.ann.entity;

/**
 * 안내문구 발송 상태 코드. (tb_ann_send_history.status - SMALLINT)
 */
public enum AnnSendStatus {

    /** 발송 대기 - 안내문구 저장 시 수신자별로 생성되는 초기 상태 */
    PENDING((short) 100),
    /** 발송 성공 */
    SUCCESS((short) 200),
    /** 발송 실패 (error_message 에 사유 기록) */
    FAIL((short) 500);

    private final short code;

    AnnSendStatus(short code) {
        this.code = code;
    }

    public short getCode() {
        return code;
    }

    public static AnnSendStatus fromCode(short code) {
        for (AnnSendStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown AnnSendStatus code: " + code);
    }
}
