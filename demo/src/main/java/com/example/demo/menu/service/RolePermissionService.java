package com.example.demo.menu.service;

import com.example.demo.menu.converter.RoleConverters;
import com.example.demo.menu.dto.ActionDetail;
import com.example.demo.menu.dto.CreateRoleRequest;
import com.example.demo.menu.dto.MenuCategoryGroup;
import com.example.demo.menu.dto.RoleLeafMenu;
import com.example.demo.menu.dto.RolePermissionsByRole;
import com.example.demo.menu.dto.RoleSubMenu;
import com.example.demo.menu.dto.RoleResponse;
import com.example.demo.menu.entity.Menu;
import com.example.demo.menu.entity.MenuPermission;
import com.example.demo.menu.entity.Role;
import com.example.demo.menu.entity.RoleMenuPermission;
import com.example.demo.menu.repository.MenuPermissionRepository;
import com.example.demo.menu.repository.MenuRepository;
import com.example.demo.menu.repository.RoleMenuPermissionRepository;
import com.example.demo.menu.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 메뉴 권한 조회 로직. (원본 Kotlin RolePermissionService 를 Java + WebFlux/R2DBC 로 포팅)
 * <p>
 * 메뉴는 {@code parent_id} 로 최대 3-depth 트리를 이룬다:
 * <pre>
 *   Level 1 (카테고리/root)  -> MenuCategoryGroup
 *     Level 2 (서브메뉴)      -> RoleSubMenu
 *       Level 3 (리프메뉴)    -> RoleLeafMenu
 * </pre>
 * 실제 액션 권한(ActionDetail)은 트리의 leaf 레벨(자식이 없는 노드)에 매핑된다.
 * <p>
 * R2DBC 로 필요한 데이터(메뉴/권한/부여매핑)를 논블로킹으로 모두 수집한 뒤,
 * 트리 조립은 순수(pure) 동기 로직으로 처리한다.
 */
@Service
public class RolePermissionService implements RoleService {

    private final RoleRepository roleRepository;
    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final RoleMenuPermissionRepository roleMenuPermissionRepository;
    private final RoleConverters roleConverters;

    public RolePermissionService(RoleRepository roleRepository,
                                 MenuRepository menuRepository,
                                 MenuPermissionRepository menuPermissionRepository,
                                 RoleMenuPermissionRepository roleMenuPermissionRepository,
                                 RoleConverters roleConverters) {
        this.roleRepository = roleRepository;
        this.menuRepository = menuRepository;
        this.menuPermissionRepository = menuPermissionRepository;
        this.roleMenuPermissionRepository = roleMenuPermissionRepository;
        this.roleConverters = roleConverters;
    }

    /**
     * role_name(AWS Cognito 그룹명 등) 으로 메뉴 권한을 조회한다. (프론트엔드 진입점)
     */
    @Override
    public Mono<RolePermissionsByRole> getMenuActionsByRoleName(String roleName) {
        return roleRepository.findByRoleName(roleName)
                .switchIfEmpty(Mono.error(() -> new RoleNotFoundException(roleName)))
                .flatMap(this::getMenuActionsForRole);
    }

    /**
     * roleId(UUID) 로 메뉴 권한을 조회한다.
     */
        @Override
        public Mono<RolePermissionsByRole> getMenuActionsByRoleId(UUID roleId) {
        return roleRepository.findById(roleId)
                .switchIfEmpty(Mono.error(() -> new RoleNotFoundException(roleId)))
                .flatMap(this::getMenuActionsForRole);
    }

    /**
     * 실제 트리 조립 로직. Role 엔티티를 받아 메뉴 권한 트리를 구성한다.
     * <p>
     * 전체 메뉴/권한/부여매핑을 논블로킹으로 모은 뒤, 순수 로직으로 트리를 조립한다.
     */
    private Mono<RolePermissionsByRole> getMenuActionsForRole(Role role) {
        Mono<List<Menu>> allMenusMono = menuRepository.findAll().collectList();
        Mono<List<MenuPermission>> allPermsMono = menuPermissionRepository.findAll().collectList();
        Mono<List<RoleMenuPermission>> roleMappingsMono =
                roleMenuPermissionRepository.findAllByRoleId(role.getId()).collectList();

        return Mono.zip(allMenusMono, allPermsMono, roleMappingsMono)
                .map(tuple -> assembleTree(role, tuple.getT1(), tuple.getT2(), tuple.getT3()));
    }

    /**
     * 특정 Role 에 종속되지 않은 전체 메뉴 트리를 조회한다. (Role 생성 화면용)
     * <p>
     * 전체 메뉴/권한을 논블로킹으로 모은 뒤, 부여여부 필터 없이 모든 액션을
     * {@code granted=false} 로 담아 트리를 조립한다.
     */
    @Override
    public Mono<List<MenuCategoryGroup>> getAllMenus() {
        Mono<List<Menu>> allMenusMono = menuRepository.findAll().collectList();
        Mono<List<MenuPermission>> allPermsMono = menuPermissionRepository.findAll().collectList();

        return Mono.zip(allMenusMono, allPermsMono)
                .map(tuple -> assembleAllMenus(tuple.getT1(), tuple.getT2()));
    }

    /**
     * 순수(pure) 트리 조립: Role 무관하게 전체 메뉴/액션을 담는다. (부여여부 필터 없음)
     */
    private List<MenuCategoryGroup> assembleAllMenus(List<Menu> allMenus,
                                                     List<MenuPermission> allPermissions) {
        Map<Integer, List<MenuPermission>> allPermsByMenuId = allPermissions.stream()
                .collect(Collectors.groupingBy(MenuPermission::getMenuId));
        Map<Integer, List<Menu>> menusByParentId = new HashMap<>();
        for (Menu menu : allMenus) {
            menusByParentId.computeIfAbsent(menu.getParentId(), k                                                                                                                                                                                                                                                         -> new ArrayList<>()).add(menu);
        }

        List<Menu> rootMenus = menusByParentId.getOrDefault(null, List.of());
        return rootMenus.stream()
                .sorted(Comparator.comparingInt(Menu::getDisplayOrder).thenComparing(Menu::getId))
                .map(root -> buildCategoryGroup(root, menusByParentId, allPermsByMenuId, Set.of(), false))
                .toList();
    }

    /**
     * 순수(pure) 트리 조립: 수집된 목록만으로 결과 DTO 를 만든다. (DB 접근 없음)
     */
    private RolePermissionsByRole assembleTree(Role role,
                                               List<Menu> allMenus,
                                               List<MenuPermission> allPermissions,
                                               List<RoleMenuPermission> roleMappings) {
        // 3. Role 권한 확인 (granted 여부용)
        Set<Long> myGrantedPermissionIds = roleMappings.stream()
                .map(RoleMenuPermission::getPermissionId)
                .collect(Collectors.toSet());

        // 4. Map 생성 (menuId -> 권한들, parentId -> 자식 메뉴들)
        Map<Integer, List<MenuPermission>> allPermsByMenuId = allPermissions.stream()
                .collect(Collectors.groupingBy(MenuPermission::getMenuId));
        // parentId 가 null 인 root 메뉴도 키(null)로 담아야 한다.
        // Collectors.groupingBy 는 null 키에서 NPE 를 던지므로 HashMap 에 직접 담는다.
        Map<Integer, List<Menu>> menusByParentId = new HashMap<>();
        for (Menu menu : allMenus) {
            menusByParentId.computeIfAbsent(menu.getParentId(), k -> new ArrayList<>()).add(menu);
        }

        // 5. 구조 조립
        List<Menu> rootMenus = menusByParentId.getOrDefault(null, List.of());

        List<MenuCategoryGroup> groups = rootMenus.stream()
                .sorted(Comparator.comparingInt(Menu::getDisplayOrder).thenComparing(Menu::getId))
                .map(root -> buildCategoryGroup(root, menusByParentId, allPermsByMenuId, myGrantedPermissionIds, true))
                .toList();

        // 엔티티 → 응답 DTO 변환은 Converters 컴포넌트에 위임한다. (b 프로젝트의 converts 패턴)
        RoleResponse roleResponse = roleConverters.converts(role);
        return new RolePermissionsByRole(roleResponse, groups);
    }

    private MenuCategoryGroup buildCategoryGroup(Menu root,
                                                 Map<Integer, List<Menu>> menusByParentId,
                                                 Map<Integer, List<MenuPermission>> allPermsByMenuId,
                                                 Set<Long> grantedIds,
                                                 boolean onlyGranted) {
        // Level 2 메뉴들 조회
        List<Menu> subMenuList = menusByParentId.getOrDefault(root.getId(), List.of());

        List<RoleSubMenu> roleSubMenus = subMenuList.stream()
                .sorted(Comparator.comparingInt(Menu::getDisplayOrder).thenComparing(Menu::getId))
                .map(subMenu -> buildSubMenu(subMenu, menusByParentId, allPermsByMenuId, grantedIds, onlyGranted))
                .toList();

        return new MenuCategoryGroup(
                root.getId(),
                root.getMenuKey(),
                root.getMenuName(),
                roleSubMenus
        );
    }

    private RoleSubMenu buildSubMenu(Menu subMenu,
                                     Map<Integer, List<Menu>> menusByParentId,
                                     Map<Integer, List<MenuPermission>> allPermsByMenuId,
                                     Set<Long> grantedIds,
                                     boolean onlyGranted) {
        // 현재 SubMenu 의 자식(Level 3)이 있는지 확인
        List<Menu> leafMenuList = menusByParentId.getOrDefault(subMenu.getId(), List.of());

        List<RoleLeafMenu> roleLeafMenus;
        List<ActionDetail> subMenuActions;

        if (!leafMenuList.isEmpty()) {
            // Case A: 3 Depth -> 2depth 에는 액션 없음, 액션은 leaf 에 채워짐
            subMenuActions = List.of();
            roleLeafMenus = leafMenuList.stream()
                    .sorted(Comparator.comparingInt(Menu::getDisplayOrder).thenComparing(Menu::getId))
                    .map(leafMenu -> {
                        List<MenuPermission> definedPerms =
                                allPermsByMenuId.getOrDefault(leafMenu.getId(), List.of());
                        List<ActionDetail> finalActions = mapActions(definedPerms, grantedIds, onlyGranted);
                        return new RoleLeafMenu(
                                leafMenu.getId(),
                                leafMenu.getMenuKey(),
                                leafMenu.getMenuName(),
                                leafMenu.getPath() != null ? leafMenu.getPath() : "",
                                finalActions
                        );
                    })
                    .toList();
        } else {
            // Case B: 2 Depth (자식이 없음 -> 본인이 Leaf 역할)
            roleLeafMenus = List.of();
            List<MenuPermission> definedPerms =
                    allPermsByMenuId.getOrDefault(subMenu.getId(), List.of());
            subMenuActions = mapActions(definedPerms, grantedIds, onlyGranted);
        }

        return new RoleSubMenu(
                subMenu.getId(),
                subMenu.getMenuKey(),
                subMenu.getMenuName(),
                roleLeafMenus, // 3 Depth 일 때 채워짐
                subMenu.getPath() != null ? subMenu.getPath() : "",
                subMenuActions // 2 Depth 일 때 채워짐
        );
    }

    /**
     * 메뉴에 정의된 권한들을, 현재 Role 의 granted 집합을 반영하여 ActionDetail 로 변환한다.
     *
     * @param permissions 해당 메뉴에 정의된 권한 목록
     * @param grantedIds  현재 Role 에게 부여된 permissionId 집합
     * @param onlyGranted true 면 부여된 권한만, false 면 정의된 모든 권한을 담는다.
     *                    (false 인 경우 granted 플래그는 grantedIds 로 계산되며,
     *                    Role 생성 화면처럼 grantedIds 가 비어있으면 모두 false)
     */
    private List<ActionDetail> mapActions(List<MenuPermission> permissions,
                                          Set<Long> grantedIds,
                                          boolean onlyGranted) {
        return permissions.stream()
                .filter(perm -> !onlyGranted || grantedIds.contains(perm.getId()))
                .sorted(Comparator.comparing(MenuPermission::getId))
                .map(perm -> new ActionDetail(
                        perm.getId(),
                        perm.getPermissionKey(),
                        perm.getAction(),
                        perm.getDescription(),
                        grantedIds.contains(perm.getId())
                ))
                .toList();
    }

    /**
     * 전체 Role 에 대한 메뉴 권한 목록. (Admin > Roles 메인화면에서 사용)
     */
    @Override
    public Flux<RolePermissionsByRole> listAllMenuActions() {
        return roleRepository.findAll()
                .concatMap(this::getMenuActionsForRole);
    }

    /**
     * Role 의 부여 권한 집합을 통째로 교체한다. (기존 매핑 전량 삭제 후 신규 매핑 삽입)
     * <p>
     * 삭제/삽입을 하나의 트랜잭션으로 묶어 중간 실패 시 롤백되도록 한다.
     * 교체 후 갱신된 트리를 다시 조립해 반환한다.
     */
    @Override
    @Transactional
    public Mono<RolePermissionsByRole> updateRolePermissions(UUID roleId,
                                                             Collection<Long> grantedPermissionIds) {
        // 중복 제거 + 입력 순서 유지
        Set<Long> targetIds = new LinkedHashSet<>(
                grantedPermissionIds == null ? List.of() : grantedPermissionIds);

        return roleRepository.findById(roleId)
                .switchIfEmpty(Mono.error(() -> new RoleNotFoundException(roleId)))
                .flatMap(role -> roleMenuPermissionRepository.deleteAllByRoleId(roleId)
                        .thenMany(Flux.fromIterable(targetIds)
                                .map(permissionId -> new RoleMenuPermission(roleId, permissionId))
                                .concatMap(roleMenuPermissionRepository::save))
                        .then(getMenuActionsForRole(role)));
    }

    /**
     * Role 을 생성하고, 요청의 메뉴권한 매핑을 함께 저장한다.
     * <p>
     * Role 저장과 매핑 삽입을 하나의 트랜잭션으로 묶어 중간 실패 시 롤백되도록 한다.
     * 저장 후 갱신된 트리를 조립해 반환한다.
     */
    @Override
    @Transactional
    public Mono<RolePermissionsByRole> createRole(CreateRoleRequest request) {
        // 중복 제거 + 입력 순서 유지
        Set<Long> targetIds = new LinkedHashSet<>(
                request.getGrantedPermissionIds() == null ? List.of() : request.getGrantedPermissionIds());

        Role role = new Role(request.getRoleName(), request.getDescription());
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());

        return roleRepository.save(role)
                .flatMap(saved -> Flux.fromIterable(targetIds)
                        .map(permissionId -> new RoleMenuPermission(saved.getId(), permissionId))
                        .concatMap(roleMenuPermissionRepository::save)
                        .then(getMenuActionsForRole(saved)));
    }

    /**
     * Role 을 삭제한다. 해당 Role 의 메뉴권한 매핑을 먼저 정리한 뒤 Role 을 삭제한다.
     * <p>
     * 매핑 삭제와 Role 삭제를 하나의 트랜잭션으로 묶는다.
     */
    @Override
    @Transactional
    public Mono<Void> deleteRole(UUID roleId) {
        return roleRepository.findById(roleId)
                .switchIfEmpty(Mono.error(() -> new RoleNotFoundException(roleId)))
                .flatMap(role -> roleMenuPermissionRepository.deleteAllByRoleId(roleId)
                        .then(roleRepository.deleteById(roleId)));
    }
}
