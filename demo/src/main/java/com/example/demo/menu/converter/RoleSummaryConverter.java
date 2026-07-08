package com.example.demo.menu.converter;

import com.example.demo.common.Converter;
import com.example.demo.menu.dto.RoleSummary;
import com.example.demo.menu.entity.Role;
import org.springframework.stereotype.Component;

/**
 * {@link Role} 엔티티를 {@link RoleSummary} 응답 DTO 로 변환한다.
 * <p>
 * b 프로젝트의 {@code converters.converts(code)} 패턴에 해당하는 예시 컨버터.
 * 서비스는 {@code new RoleSummary(...)} 를 직접 만들지 않고 이 컴포넌트를 주입받아 사용한다.
 */
@Component
public class RoleSummaryConverter implements Converter<Role, RoleSummary> {

    @Override
    public RoleSummary convert(Role source) {
        return new RoleSummary(
                source.getId(),
                source.getRoleName(),
                source.getDescription(),
                // userCount 는 Role 엔티티에 없는 값. 별도 집계 전까지 0 으로 둔다. (기존 로직 유지)
                0L
        );
    }
}
