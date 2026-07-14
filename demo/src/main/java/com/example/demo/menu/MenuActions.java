package com.example.demo.menu;

import com.example.demo.menu.entity.MenuPermission;

import java.util.List;

/**
 * 모든 메뉴에 공통으로 부여되는 고정 5종 액션 권한 정의.
 * <p>
 * 메뉴가 생성될 때마다 이 5종에 대응하는 {@link MenuPermission} 5개가 자동 생성된다.
 * (permission_key = {menuKey}_{action} 규칙으로 유일성 보장)
 */
public final class MenuActions {

    private MenuActions() {
    }

    /** 고정 액션 정의: 액션명 + 설명. 순서가 곧 화면 표시 순서. */
    public enum Action {
        READ("조회"),
        CREATE("등록"),
        UPDATE("수정"),
        DELETE("삭제"),
        EXPORT("다운로드");

        private final String description;

        Action(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 특정 메뉴에 대한 고정 5종 {@link MenuPermission} 목록을 만든다. (id 는 IDENTITY 로 저장 시 채워짐)
     *
     * @param menuId  소속 메뉴 id
     * @param menuKey 메뉴 키 (permission_key 접두어로 사용)
     */
    public static List<MenuPermission> buildFor(Integer menuId, String menuKey) {
        return java.util.Arrays.stream(Action.values())
                .map(action -> new MenuPermission(
                        menuKey + "_" + action.name(),
                        menuId,
                        action.name(),
                        action.getDescription()))
                .toList();
    }
}
