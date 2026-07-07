package com.example.demo.menu.service;

import com.example.demo.menu.dto.ActionDetail;
import com.example.demo.menu.dto.MenuCategoryGroup;
import com.example.demo.menu.dto.RoleLeafMenu;
import com.example.demo.menu.dto.RolePermissionsByRole;
import com.example.demo.menu.dto.RoleSubMenu;
import com.example.demo.menu.dto.RoleSummary;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 메뉴 권한 조회 로직. (원본 Kotlin RolePermissionService 를 Java + JPA 로 포팅)
 * <p>
 * 메뉴는 {@code parent_id} 로 최대 3-depth 트리를 이룬다:
 * <pre>
 *   Level 1 (카테고리/root)  -> MenuCategoryGroup
 *     Level 2 (서브메뉴)      -> RoleSubMenu
 *       Level 3 (리프메뉴)    -> RoleLeafMenu
 * </pre>
 * 실제 액션 권한(ActionDetail)은 트리의 leaf 레벨(자식이 없는 노드)에 매핑된다.
 */
@Service
public class RolePermissionService {

    /**
     * 부모 키가 이 집합에 속하면 하위 액션을 항상 granted 로 노출하는 "공개(open)" 정책 메뉴.
     * (원본 주석: 부모 키 API_GUIDE, API_PLAYGROUND)
     */
    private static final Set<String> OPEN_POLICY_KEYS = Set.of("API_GUIDE", "API_PLAYGROUND");

    private final RoleRepository roleRepository;
    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final RoleMenuPermissionRepository roleMenuPermissionRepository;

    public RolePermissionService(RoleRepository roleRepository,
                                 MenuRepository menuRepository,
                                 MenuPermissionRepository menuPermissionRepository,
                                 RoleMenuPermissionRepository roleMenuPermissionRepository) {
        this.roleRepository = roleRepository;
        this.menuRepository = menuRepository;
        this.menuPermissionRepository = menuPermissionRepository;
        this.roleMenuPermissionRepository = roleMenuPermissionRepository;
    }

    /**
     * role_name(AWS Cognito 그룹명 등) 으로 메뉴 권한을 조회한다. (프론트엔드 진입점)
     */
    @Transactional(readOnly = true)
    public RolePermissionsByRole getMenuActionsByRoleName(String roleName) {
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new RoleNotFoundException(roleName));
        return getMenuActionsForRole(role);
    }

    /**
     * roleId(UUID) 로 메뉴 권한을 조회한다.
     */
    @Transactional(readOnly = true)
    public RolePermissionsByRole getMenuActionsByRoleId(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RoleNotFoundException(roleId));
        return getMenuActionsForRole(role);
    }

    /**
     * 실제 트리 조립 로직. Role 엔티티를 받아 메뉴 권한 트리를 구성한다.
     */
    private RolePermissionsByRole getMenuActionsForRole(Role role) {
        // 2. 전체 메뉴 및 권한 조회
        List<Menu> allMenus = menuRepository.findAll();
        List<MenuPermission> allPermissions = menuPermissionRepository.findAll();

        // 3. Role 권한 확인 (granted 여부용)
        List<RoleMenuPermission> roleMappings =
                roleMenuPermissionRepository.findAllByRoleIdIn(List.of(role.getId()));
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
                .map(root -> buildCategoryGroup(root, menusByParentId, allPermsByMenuId, myGrantedPermissionIds))
                .sorted(Comparator.comparing(MenuCategoryGroup::menuId))
                .toList();

        RoleSummary roleSummary = new RoleSummary(
                role.getId(),
                role.getRoleName(),
                role.getDescription(),
                0L
        );
        return new RolePermissionsByRole(roleSummary, groups);
    }

    private MenuCategoryGroup buildCategoryGroup(Menu root,
                                                 Map<Integer, List<Menu>> menusByParentId,
                                                 Map<Integer, List<MenuPermission>> allPermsByMenuId,
                                                 Set<Long> grantedIds) {
        // Level 2 메뉴들 조회
        List<Menu> subMenuList = menusByParentId.getOrDefault(root.getId(), List.of());

        List<RoleSubMenu> roleSubMenus = subMenuList.stream()
                .map(subMenu -> buildSubMenu(subMenu, menusByParentId, allPermsByMenuId, grantedIds))
                .sorted(Comparator.comparing(RoleSubMenu::subMenuId))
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
                                     Set<Long> grantedIds) {
        // 현재 SubMenu 의 자식(Level 3)이 있는지 확인
        List<Menu> leafMenuList = menusByParentId.getOrDefault(subMenu.getId(), List.of());

        List<RoleLeafMenu> roleLeafMenus;
        List<ActionDetail> subMenuActions;

        if (!leafMenuList.isEmpty()) {
            // Case A: 3 Depth -> 2depth 에는 액션 없음, 액션은 leaf 에 채워짐
            subMenuActions = List.of();
            roleLeafMenus = leafMenuList.stream()
                    .map(leafMenu -> {
                        List<MenuPermission> definedPerms =
                                allPermsByMenuId.getOrDefault(leafMenu.getId(), List.of());
                        List<ActionDetail> finalActions = mapActionsWithPolicy(
                                definedPerms,
                                grantedIds,
                                subMenu.getMenuKey() // 부모 키 (API_GUIDE, API_PLAYGROUND)
                        );
                        return new RoleLeafMenu(
                                leafMenu.getId(),
                                leafMenu.getMenuKey(),
                                leafMenu.getMenuName(),
                                leafMenu.getPath() != null ? leafMenu.getPath() : "",
                                finalActions
                        );
                    })
                    .sorted(Comparator.comparing(RoleLeafMenu::leafMenuId))
                    .toList();
        } else {
            // Case B: 2 Depth (자식이 없음 -> 본인이 Leaf 역할)
            roleLeafMenus = List.of();
            List<MenuPermission> definedPerms =
                    allPermsByMenuId.getOrDefault(subMenu.getId(), List.of());
            subMenuActions = mapActionsWithPolicy(
                    definedPerms,
                    grantedIds,
                    subMenu.getMenuKey() // 부모 키 (API_GUIDE, API_PLAYGROUND)
            );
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
     * 메뉴에 정의된 권한들을, 현재 Role 의 granted 집합과 정책 키를 반영하여 ActionDetail 로 변환한다.
     *
     * @param permissions 해당 메뉴에 정의된 권한 목록
     * @param grantedIds  현재 Role 에게 부여된 permissionId 집합
     * @param policyKey   부모 메뉴 키 (OPEN_POLICY_KEYS 에 해당하면 항상 granted 처리)
     */
    private List<ActionDetail> mapActionsWithPolicy(List<MenuPermission> permissions,
                                                    Set<Long> grantedIds,
                                                    String policyKey) {
        boolean openPolicy = policyKey != null && OPEN_POLICY_KEYS.contains(policyKey);
        return permissions.stream()
                .sorted(Comparator.comparing(MenuPermission::getId))
                .map(perm -> new ActionDetail(
                        perm.getId(),
                        perm.getPermissionKey(),
                        perm.getAction(),
                        perm.getDescription(),
                        openPolicy || grantedIds.contains(perm.getId())
                ))
                .toList();
    }

    /**
     * 전체 Role 에 대한 메뉴 권한 목록. (Admin > Roles 메인화면에서 사용)
     */
    @Transactional(readOnly = true)
    public List<RolePermissionsByRole> listAllMenuActions() {
        return roleRepository.findAll().stream()
                .map(this::getMenuActionsForRole)
                .toList();
    }
}
