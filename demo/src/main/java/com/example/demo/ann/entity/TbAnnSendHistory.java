package com.example.demo.ann.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann_send_history - 안내문구 발송 이력
 * <p>
 * 수신자 1명에게 1번 발송(시도)할 때마다 1행. 메일 API 응답을 받은 뒤
 * 결과에 따라 status 200(성공) / 500(실패)으로 저장한다. ({@link AnnSendStatus})
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("tb_ann_send_history")
public class TbAnnSendHistory implements Persistable<String> {

    @Id
    private String id;

    private String annId;
    private String receiverId;
    private int status;
    private String errorMessage;
    private LocalDateTime attemptDate;
    private LocalDateTime sendDate;
    private String creator;
    private LocalDateTime createDate;

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return this.id == null;
    }
}
