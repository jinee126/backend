package com.example.demo.menu;

import com.example.demo.menu.entity.Menu;
import com.example.demo.menu.entity.MenuPermission;
import com.example.demo.menu.entity.Role;
import com.example.demo.menu.entity.RoleMenuPermission;
import com.example.demo.menu.service.MenuAdminService;
import com.example.demo.menu.repository.MenuPermissionRepository;
import com.example.demo.menu.repository.MenuRepository;
import com.example.demo.menu.repository.RoleMenuPermissionRepository;
import com.example.demo.menu.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 데모용 샘플 데이터 시더.
 * <p>
 * 다음 세 가지 케이스를 모두 검증할 수 있도록 구성한다:
 * <ul>
 *     <li>Case B (2-depth): USER_MGMT - 자식 없이 본인이 leaf</li>
 *     <li>Case A (3-depth): API_GUIDE - 하위 leaf 메뉴에 액션 매핑</li>
 *     <li>Open policy: API_GUIDE 하위는 부여 여부와 무관하게 granted=true</li>
 * </ul>
 * <p>
 * R2DBC 이므로 리액티브 체인으로 시딩하고, 애플리케이션 기동 시점에 한 번 block 한다.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final RoleMenuPermissionRepository roleMenuPermissionRepository;

    public DemoDataSeeder(RoleRepository roleRepository,
                          MenuRepository menuRepository,
                          MenuPermissionRepository menuPermissionRepository,
                          RoleMenuPermissionRepository roleMenuPermissionRepository) {
        this.roleRepository = roleRepository;
        this.menuRepository = menuRepository;
        this.menuPermissionRepository = menuPermissionRepository;
        this.roleMenuPermissionRepository = roleMenuPermissionRepository;
    }

    @Override
    public void run(String... args) {
        roleRepository.count()
                .filter(count -> count == 0)
                .flatMap(count -> seed())
                .block();
    }

    private Mono<Void> seed() {
        // Role (UUID 는 생성자에서 이미 채워지므로 save 전에도 getId() 사용 가능)
        Role admin = new Role("ADMIN", "관리자");

        // 메뉴 트리
        //  1. DASHBOARD (root)
        //     10. USER_MGMT (2-depth leaf)
        //     11. API_GUIDE (3-depth parent)
        //        100. API_GUIDE_OVERVIEW (leaf)
        List<Menu> menus = List.of(
                new Menu(1, "DASHBOARD", "대시보드", "/dashboard", null, 0),
                new Menu(10, "USER_MGMT", "사용자관리", "/users", 1, 0),
                new Menu(11, "API_GUIDE", "API 가이드", "/api-guide", 1, 1),
                new Menu(100, "API_GUIDE_OVERVIEW", "개요", "/api-guide/overview", 11, 0)
        );

        // 각 메뉴마다 고정 5종(APPROVE/READ/CREATE/UPDATE/DELETE) 권한을 자동 생성한다.
        List<MenuPermission> permissions = menus.stream()
                .flatMap(menu -> MenuAdminService.buildPermissions(menu.getId(), menu.getMenuKey()).stream())
                .toList();

        return roleRepository.save(admin)
                .thenMany(menuRepository.saveAll(menus))
                .thenMany(menuPermissionRepository.saveAll(permissions))
                .collectList()
                .flatMap(savedPerms -> {
                    // 데모: USER_MGMT(10) 의 5종 전체 + API_GUIDE_OVERVIEW(100) 의 READ 를 ADMIN 에 부여
                    List<RoleMenuPermission> grants = savedPerms.stream()
                            .filter(p -> p.getMenuId() == 10
                                    || (p.getMenuId() == 100 && "READ".equals(p.getAction())))
                            .map(p -> new RoleMenuPermission(admin.getId(), p.getId()))
                            .toList();
                    return Flux.fromIterable(grants)
                            .concatMap(roleMenuPermissionRepository::save)
                            .then();
                })
                .doOnSuccess(saved ->
                        System.out.println("[DemoDataSeeder] seeded ADMIN role id = " + admin.getId()))
                .then();
    }
}
