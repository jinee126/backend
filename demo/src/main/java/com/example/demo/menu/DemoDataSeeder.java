package com.example.demo.menu;

import com.example.demo.menu.entity.Menu;
import com.example.demo.menu.entity.MenuPermission;
import com.example.demo.menu.entity.Role;
import com.example.demo.menu.entity.RoleMenuPermission;
import com.example.demo.menu.repository.MenuPermissionRepository;
import com.example.demo.menu.repository.MenuRepository;
import com.example.demo.menu.repository.RoleMenuPermissionRepository;
import com.example.demo.menu.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 데모용 샘플 데이터 시더.
 * <p>
 * 다음 세 가지 케이스를 모두 검증할 수 있도록 구성한다:
 * <ul>
 *     <li>Case B (2-depth): USER_MGMT - 자식 없이 본인이 leaf</li>
 *     <li>Case A (3-depth): API_GUIDE - 하위 leaf 메뉴에 액션 매핑</li>
 *     <li>Open policy: API_GUIDE 하위는 부여 여부와 무관하게 granted=true</li>
 * </ul>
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
        if (roleRepository.count() > 0) {
            return;
        }

        // Role
        Role admin = roleRepository.save(new Role("ADMIN", "관리자"));

        // 메뉴 트리
        //  1. DASHBOARD (root)
        //     10. USER_MGMT (2-depth leaf)
        //     11. API_GUIDE (3-depth parent, open policy)
        //        100. API_GUIDE_OVERVIEW (leaf)
        menuRepository.save(new Menu(1, "DASHBOARD", "대시보드", "/dashboard", null, 0));
        menuRepository.save(new Menu(10, "USER_MGMT", "사용자관리", "/users", 1, 0));
        menuRepository.save(new Menu(11, "API_GUIDE", "API 가이드", "/api-guide", 1, 1));
        menuRepository.save(new Menu(100, "API_GUIDE_OVERVIEW", "개요", "/api-guide/overview", 11, 0));

        // 메뉴 권한 (액션)
        MenuPermission userRead = menuPermissionRepository.save(
                new MenuPermission("USER_READ", 10, "READ", "사용자 조회"));
        menuPermissionRepository.save(
                new MenuPermission("USER_WRITE", 10, "WRITE", "사용자 수정"));
        menuPermissionRepository.save(
                new MenuPermission("GUIDE_READ", 100, "READ", "가이드 조회"));

        // Role 에 USER_READ 만 부여 -> USER_WRITE 는 granted=false,
        // GUIDE_READ 는 open policy 로 granted=true 가 되어야 한다.
        roleMenuPermissionRepository.save(new RoleMenuPermission(admin.getId(), userRead.getId()));

        System.out.println("[DemoDataSeeder] seeded ADMIN role id = " + admin.getId());
    }
}
