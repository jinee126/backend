package com.example.demo.ann.models;

import com.example.demo.ann.entity.TbAnnContent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class AnnContentConverters {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 등록: 요청 → 신규 엔티티 */
    public TbAnnContent converts(AnnContent origin) {
        TbAnnContent target = new TbAnnContent();
        target.setTitle(origin.getTitle());
        target.setType(origin.getType());
        target.setContents(origin.getContents());
        target.setCreator(origin.getCreator());
        target.setEditor(origin.getCreator());

        return target;
    }

    /** 수정: 요청 값이 있는 필드만 기존 엔티티에 반영 */
    public TbAnnContent converts(TbAnnContent target, AnnContent origin) {
        Optional.ofNullable(origin.getTitle()).ifPresent(target::setTitle);
        Optional.ofNullable(origin.getType()).ifPresent(target::setType);
        Optional.ofNullable(origin.getContents()).ifPresent(target::setContents);
        Optional.ofNullable(origin.getEditor() != null ? origin.getEditor() : origin.getCreator())
                .ifPresent(target::setEditor);
        // MySQL ON UPDATE 는 컬럼을 기존 값 그대로 명시하면 갱신되지 않으므로 직접 넣는다.
        target.setUpdateDate(LocalDateTime.now());
        return target;
    }

    /** 삭제(소프트): disable = true 로 바꾸고 수정자/수정일을 기록한다. */
    public TbAnnContent disable(TbAnnContent target, String editor) {
        target.setDisable(true);
        Optional.ofNullable(editor).ifPresent(target::setEditor);
        // MySQL ON UPDATE 는 컬럼을 기존 값 그대로 명시하면 갱신되지 않으므로 직접 넣는다.
        target.setUpdateDate(LocalDateTime.now());
        return target;
    }

    /** 목록 항목: 엔티티 → 모델 */
    public AnnContent converts(TbAnnContent origin) {
        AnnContent target = new AnnContent();
        target.setId(origin.getId());
        target.setTitle(origin.getTitle());
        target.setType(origin.getType());
        target.setContents(origin.getContents());
        target.setCreator(origin.getCreator());
        target.setEditor(origin.getEditor());
        target.setCreateDate(origin.getCreateDate() == null ? null : origin.getCreateDate().format(DATE_FORMAT));
        return target;
    }

    /** 상세: 엔티티 + 대상 수신자 → 상세 응답 */
    public AnnContentReponse converts(TbAnnContent origin, List<AnnReceiverResponse> receivers) {
        AnnContentReponse target = new AnnContentReponse();
        target.setId(origin.getId());
        target.setTitle(origin.getTitle());
        target.setType(origin.getType());
        target.setContents(origin.getContents());
        target.setReceivers(receivers);
        target.setCreator(origin.getCreator());
        target.setEditor(origin.getEditor());
        target.setCreateDate(origin.getCreateDate());
        target.setUpdateDate(origin.getUpdateDate());
        return target;
    }
}
