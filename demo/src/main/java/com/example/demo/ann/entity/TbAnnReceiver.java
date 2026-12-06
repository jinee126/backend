package com.example.demo.ann.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann_receiver - 안내문구 ↔ 수신자 매핑 (1:N)
 * <p>
 * PK 가 (ann_id, receiver_id) 복합키라 단일 id 컬럼이 없다.
 * 매핑은 추가/삭제만 하고 수정하지 않으므로 {@link #isNew()} 를 항상 true 로 두어
 * {@code save()} 가 언제나 INSERT 로 동작하게 한다.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("tb_ann_receiver")
public class TbAnnReceiver implements Persistable<String> {

    private Long annId;
    private Long receiverId;
    private String creator;
    private LocalDateTime createDate;

    /** 단일 id 컬럼 없음 */
    @Override
    public String getId() {
        return null;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
