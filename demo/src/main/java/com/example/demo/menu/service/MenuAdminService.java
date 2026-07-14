package com.example.demo.menu.service;

import com.example.demo.common.ErrorCode;
import com.example.demo.menu.MenuActions;
import com.example.demo.menu.dto.CreateMenuRequest;
import com.example.demo.menu.dto.MenuNode;
import com.example.demo.menu.dto.UpdateMenuRequest;
import com.example.demo.menu.entity.Menu;
import com.example.demo.menu.entity.MenuPermission;
import com.example.demo.menu.repository.MenuPermissionRepository;
import com.example.demo.menu.repository.MenuRepository;
import com.example.demo.menu.repository.RoleMenuPermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 메뉴 구성(구조) 관리 서비스. 메뉴 CRUD 와, 생성 시 고정 5종 권한 자동 생성을 담당한다.
 * <p>
 * (Role 별 권한 부여/회수는 {@link RolePermissionService} 담당 - 관심사 분리)
 */
@Service
public class MenuAdminService {

    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final RoleMenuPermissionRepository roleMenuPermissionRepository;

    public MenuAdminService(MenuRepository menuRepository,
                            MenuPermissionRepository menuPermissionRepository,
                            RoleMenuPermissionRepository roleMenuPermissionRepository) {
        this.menuRepository = menuRepository;
        this.menuPermissionRepository = menuPermissionRepository;
        this.roleMenuPermissionRepository = roleMenuPermissionRepository;
    }

    /** 전체 메뉴를 트리(MenuNode) 형태로 조회한다. */
    public Mono<List<MenuNode>> getTree() {
        return menuRepository.findAll().collectList().map(this::assembleTree);
    }

    /**
     * 메뉴 생성. id 는 서버가 채번(max+1)하고, 고정 5종 권한을 자동 생성한다.
     */
    @Transactional
    public Mono<List<MenuNode>> create(CreateMenuRequest request) {
        return menuRepository.findAll().collectList()
                .flatMap(existing -> {
                    boolean duplicated = existing.stream()
                            .anyMatch(m -> m.getMenuKey().equals(request.getMenuKey()));
                    if (duplicated) {
                        return Mono.error(new MenuException(
                                ErrorCode.MENU_DUPLICATE_KEY, request.getMenuKey()));
                    }
                    int nextId = existing.stream().mapToInt(Menu::getId).max().orElse(0) + 1;

                    Menu menu = new Menu(
                            nextId,
                            request.getMenuKey(),
                            request.getMenuName(),
                            request.getPath(),
                            request.getParentId(),
                            request.getDisplayOrder());
                    menu.setCreatedAt(LocalDateTime.now());
                    menu.setUpdatedAt(LocalDateTime.now());

                    List<MenuPermission> permissions =
                            MenuActions.buildFor(nextId, request.getMenuKey());

                    return menuRepository.save(menu)
                            .thenMany(menuPermissionRepository.saveAll(permissions))
                            .then();
                })
                .then(getTree());
    }

    /**
     * 메뉴 수정. 구조/표시 속성만 변경한다. (menuKey 는 권한 키 접두어라 불변)
     */
    @Transactional
    public Mono<List<MenuNode>> update(Integer id, UpdateMenuRequest request) {
        return menuRepository.findById(id)
                .switchIfEmpty(Mono.error(() -> new MenuException(
                        ErrorCode.MENU_NOT_FOUND, "id=" + id)))
                .flatMap(menu -> {
                    menu.setMenuName(request.getMenuName());
                    menu.setPath(request.getPath());
                    menu.setParentId(request.getParentId());
                    menu.setDisplayOrder(request.getDisplayOrder());
                    menu.setActive(request.isActive());
                    menu.setUpdatedAt(LocalDateTime.now());
                    return menuRepository.save(menu);
                })
                .then(getTree());
    }

    /**
     * 메뉴 삭제. 하위 메뉴가 있으면 거부한다.
     * 삭제 시 해당 메뉴의 권한(tb_menu_permissions)과 그 권한을 참조하는
     * Role 매핑(tb_role_menu_permissions)도 함께 정리한다.
     */
    @Transactional
    public Mono<List<MenuNode>> delete(Integer id) {
        Mono<Menu> menuMono = menuRepository.findById(id)
                .switchIfEmpty(Mono.error(() -> new MenuException(
                        ErrorCode.MENU_NOT_FOUND, "id=" + id)));

        return menuMono
                .flatMap(menu -> menuRepository.findAll()
                        .any(m -> id.equals(m.getParentId()))
                        .flatMap(hasChildren -> {
                            if (Boolean.TRUE.equals(hasChildren)) {
                                return Mono.error(new MenuException(
                                        ErrorCode.MENU_HAS_CHILDREN, "id=" + id));
                            }
                            return deleteMenuCascade(id);
                        }))
                .then(getTree());
    }

    /** 메뉴 + 권한 + Role 매핑을 순서대로 정리한다. */
    private Mono<Void> deleteMenuCascade(Integer menuId) {
        return menuPermissionRepository.findAllByMenuId(menuId)
                .map(MenuPermission::getId)
                .collectList()
                .flatMap(permissionIds -> {
                    Mono<Void> cleanupMappings = permissionIds.isEmpty()
                            ? Mono.empty()
                            : roleMenuPermissionRepository.deleteAllByPermissionIdIn(permissionIds);
                    return cleanupMappings
                            .then(menuPermissionRepository.deleteAllByMenuId(menuId))
                            .then(menuRepository.deleteById(menuId));
                });
    }

    /** 평면 메뉴 목록을 parentId 기준 트리로 조립한다. (표시순서 -> id 순 정렬) */
    private List<MenuNode> assembleTree(List<Menu> allMenus) {
        Map<Integer, List<Menu>> byParent = new HashMap<>();
        for (Menu menu : allMenus) {
            byParent.computeIfAbsent(menu.getParentId(), k -> new ArrayList<>()).add(menu);
        }
        return buildChildren(null, byParent);
    }

    private List<MenuNode> buildChildren(Integer parentId, Map<Integer, List<Menu>> byParent) {
        return byParent.getOrDefault(parentId, List.of()).stream()
                .sorted(Comparator.comparingInt(Menu::getDisplayOrder).thenComparing(Menu::getId))
                .map(menu -> new MenuNode(
                        menu.getId(),
                        menu.getMenuKey(),
                        menu.getMenuName(),
                        menu.getPath(),
                        menu.getParentId(),
                        menu.getDisplayOrder(),
                        menu.isActive(),
                        buildChildren(menu.getId(), byParent)))
                .toList();
    }
}
