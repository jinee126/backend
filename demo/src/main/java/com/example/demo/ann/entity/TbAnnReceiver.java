package com.example.demo.ann.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * tb_ann_receiver - 안내문구 ↔ 수신자 매핑 (1:N)
 * <p>
 * PK 가 (ann_id, receiver_id) 복합키라 단일 {@code @Id} 를 두지 않는다.
 * Spring Data R2DBC 는 복합키 {@code R2dbcRepository} 를 지원하지 않으므로,
 * {@code AnnReceiverRepository} 에서 {@code R2dbcEntityTemplate} 으로 저장/조회/삭제한다.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("tb_ann_receiver")
public class TbAnnReceiver {

    private Long annId;
    private Long receiverId;
    private String creator;
    private LocalDateTime createDate;
}
