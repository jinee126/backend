package com.example.demo.menu.controller;

import com.example.demo.common.ApiResult;
import com.example.demo.menu.dto.CreateMenuRequest;
import com.example.demo.menu.dto.MenuNode;
import com.example.demo.menu.dto.UpdateMenuRequest;
import com.example.demo.menu.service.MenuAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 메뉴 구성(구조) 관리 API. (메뉴 관리 화면 전용 - 권한 부여와 무관)
 * <p>
 * 모든 변경 API 는 갱신된 전체 메뉴 트리를 반환한다.
 */
@RestController
@RequestMapping("/api/v1/admin/menus")
public class MenuAdminController {

    private final MenuAdminService menuAdminService;

    public MenuAdminController(MenuAdminService menuAdminService) {
        this.menuAdminService = menuAdminService;
    }

    /** 전체 메뉴 트리 조회 */
    @GetMapping
    public Mono<ResponseEntity<ApiResult<List<MenuNode>>>> getTree() {
        return menuAdminService.getTree().map(ApiResult::success);
    }

    /** 메뉴 생성 (고정 5종 권한 자동 생성) */
    @PostMapping
    public Mono<ResponseEntity<ApiResult<List<MenuNode>>>> create(
            @RequestBody CreateMenuRequest request) {
        return menuAdminService.create(request).map(ApiResult::success);
    }

    /** 메뉴 수정 (구조/표시 속성) */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<ApiResult<List<MenuNode>>>> update(
            @PathVariable Integer id,
            @RequestBody UpdateMenuRequest request) {
        return menuAdminService.update(id, request).map(ApiResult::success);
    }

    /** 메뉴 삭제 (하위 메뉴가 없을 때만) */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResult<List<MenuNode>>>> delete(@PathVariable Integer id) {
        return menuAdminService.delete(id).map(ApiResult::success);
    }
}
