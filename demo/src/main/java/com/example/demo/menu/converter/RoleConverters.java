package com.example.demo.menu.converter;

import com.example.demo.menu.dto.RoleResponse;
import com.example.demo.menu.entity.Role;
import org.springframework.stereotype.Component;

/**
 * Role 도메인 변환 모음. (b 프로젝트의 {@code ReceiverConverters} 컨벤션)
 * <p>
 * 인터페이스 없이 {@code @Component} 하나에 방향별 {@code converts} 오버로딩 메서드를 모은다.
 * 서비스는 {@code new RoleResponse(...)} 를 직접 만들지 않고 이 컴포넌트를 주입받아
 * {@code roleConverters.converts(role)} 로 변환한다.
 */
@Component
public class RoleConverters {

    /**
     * DB 엔티티({@link Role}) → 응답 DTO({@link RoleResponse}) 변환.
     */
    public RoleResponse converts(Role origin) {
        RoleResponse target = new RoleResponse();
        target.setId(origin.getId());
        target.setRoleName(origin.getRoleName());
        target.setDescription(origin.getDescription());
        // userCount 는 Role 엔티티에 없는 값. 별도 집계 전까지 0 으로 둔다. (기존 로직 유지)
        target.setUserCount(0L);
        return target;
    }
}
