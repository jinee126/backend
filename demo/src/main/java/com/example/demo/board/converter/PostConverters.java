package com.example.demo.board.converter;

import com.example.demo.board.dto.PostResponse;
import com.example.demo.board.entity.Post;
import org.springframework.stereotype.Component;

/**
 * 게시판 도메인 변환 모음. ({@code RoleConverters} 컨벤션 동일)
 * <p>
 * 서비스는 {@code new PostResponse(...)} 를 직접 만들지 않고 이 컴포넌트를 주입받아
 * {@code postConverters.converts(post)} 로 변환한다.
 */
@Component
public class PostConverters {

    /**
     * DB 엔티티({@link Post}) → 응답 DTO({@link PostResponse}) 변환.
     */
    public PostResponse converts(Post origin) {
        PostResponse target = new PostResponse();
        target.setId(origin.getId());
        target.setTitle(origin.getTitle());
        target.setContent(origin.getContent());
        target.setAuthor(origin.getAuthor());
        target.setViewCount(origin.getViewCount());
        target.setCreatedAt(origin.getCreatedAt());
        return target;
    }
}
