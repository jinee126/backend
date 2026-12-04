package com.example.demo.ann.converter;

import com.example.demo.ann.dto.AnnListResponse;
import com.example.demo.ann.dto.AnnReceiverResponse;
import com.example.demo.ann.dto.AnnResponse;
import com.example.demo.ann.entity.Ann;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 안내문구 도메인 변환 모음. ({@code PostConverters} 컨벤션 동일)
 */
@Component
public class AnnConverters {

    /** 엔티티 + 수신자 목록 → 상세 응답 */
    public AnnResponse converts(Ann origin, List<AnnReceiverResponse> receivers) {
        AnnResponse target = new AnnResponse();
        target.setId(origin.getId());
        target.setTitle(origin.getTitle());
        target.setType(origin.getType());
        target.setContent(origin.getContent());
        target.setReceivers(receivers);
        target.setCreator(origin.getCreator());
        target.setEditor(origin.getEditor());
        target.setCreateDate(origin.getCreateDate());
        target.setUpdateDate(origin.getUpdateDate());
        return target;
    }

    /** 엔티티 → 목록 응답 */
    public AnnListResponse convertsToList(Ann origin) {
        AnnListResponse target = new AnnListResponse();
        target.setId(origin.getId());
        target.setTitle(origin.getTitle());
        target.setType(origin.getType());
        target.setCreator(origin.getCreator());
        target.setCreateDate(origin.getCreateDate());
        target.setUpdateDate(origin.getUpdateDate());
        return target;
    }
}
