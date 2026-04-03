package com.cloud.govern.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.cloud.govern.auth.dto.LoginDTO;
import com.cloud.govern.auth.dto.LoginVO;
import com.cloud.govern.auth.dto.UserInfoVO;
import com.cloud.govern.auth.entity.SysUser;
import com.cloud.govern.auth.mapper.SysUserMapper;
import com.cloud.govern.common.enums.ErrorCode;
import com.cloud.govern.common.exception.BusinessException;
import com.cloud.govern.system.entity.SysMenu;
import com.cloud.govern.system.entity.SysRole;
import com.cloud.govern.system.mapper.SysMenuMapper;
import com.cloud.govern.system.mapper.SysRoleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AuthService 单元测试
 *
 * @author cloud-govern
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private SysMenuMapper sysMenuMapper;

    @InjectMocks
    private AuthService authService;

    private SysUser testUser;
    private List<SysRole> testRoles;
    private List<SysMenu> testMenus;

    @BeforeEach
    void setUp() {
        // 准备测试用户
        testUser = new SysUser();
        testUser.setId(1L);
        testUser.setUsername("admin");
        testUser.setPassword(BCrypt.hashpw("admin123"));
        testUser.setNickname("超级管理员");
        testUser.setEmail("admin@cloudgovern.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);

        // 准备测试角色
        testRoles = new ArrayList<>();
        SysRole adminRole = new SysRole();
        adminRole.setId(1L);
        adminRole.setRoleName("超级管理员");
        adminRole.setRoleKey("admin");
        adminRole.setStatus(1);
        testRoles.add(adminRole);

        SysRole userRole = new SysRole();
        userRole.setId(2L);
        userRole.setRoleName("普通用户");
        userRole.setRoleKey("user");
        userRole.setStatus(1);
        testRoles.add(userRole);

        // 准备测试菜单
        testMenus = new ArrayList<>();
        SysMenu menu1 = new SysMenu();
        menu1.setId(1L);
        menu1.setMenuName("用户管理");
        menu1.setPerms("system:user:list");
        menu1.setStatus(1);
        testMenus.add(menu1);

        SysMenu menu2 = new SysMenu();
        menu2.setId(2L);
        menu2.setMenuName("角色管理");
        menu2.setPerms("system:role:list");
        menu2.setStatus(1);
        testMenus.add(menu2);
    }

    @Test
    void testLogin_Success() {
        // 准备测试数据
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("admin123");

        when(sysUserMapper.selectOne(any())).thenReturn(testUser);
        when(sysRoleMapper.selectRolesByUserId(1L)).thenReturn(testRoles);
        when(sysMenuMapper.selectMenusByUserId(1L)).thenReturn(testMenus);

        try (MockedStatic<StpUtil> mockedStatic = mockStatic(StpUtil.class)) {
            mockedStatic.when(() -> StpUtil.login(1L)).thenAnswer(invocation -> null);
            mockedStatic.when(StpUtil::getTokenInfo).thenReturn(createMockTokenInfo());

            // 执行测试
            LoginVO result = authService.login(loginDTO);

            // 验证结果
            assertNotNull(result);
            assertEquals("admin", result.getUsername());
            assertEquals("超级管理员", result.getNickname());
            assertEquals(1L, result.getUserId());
            assertTrue(result.getRoles().contains("admin"));
            assertTrue(result.getRoles().contains("user"));
            assertTrue(result.getPermissions().contains("system:user:list"));
            assertTrue(result.getPermissions().contains("system:role:list"));
        }

        verify(sysUserMapper).selectOne(any());
        verify(sysRoleMapper).selectRolesByUserId(1L);
        verify(sysMenuMapper).selectMenusByUserId(1L);
    }

    @Test
    void testLogin_UserNotFound() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("nonexistent");
        loginDTO.setPassword("password");

        when(sysUserMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(ErrorCode.LOGIN_ERROR.getCode(), exception.getCode());
        verify(sysUserMapper).selectOne(any());
        verifyNoMoreInteractions(sysRoleMapper, sysMenuMapper);
    }

    @Test
    void testLogin_WrongPassword() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("wrongpassword");

        when(sysUserMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(ErrorCode.LOGIN_ERROR.getCode(), exception.getCode());
        verify(sysUserMapper).selectOne(any());
    }

    @Test
    void testLogin_AccountDisabled() {
        testUser.setStatus(0); // 禁用状态

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("admin123");

        when(sysUserMapper.selectOne(any())).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO);
        });

        assertEquals(ErrorCode.ACCOUNT_DISABLED.getCode(), exception.getCode());
    }

    @Test
    void testGetUserInfo_Success() {
        when(sysUserMapper.selectById(1L)).thenReturn(testUser);
        when(sysRoleMapper.selectRolesByUserId(1L)).thenReturn(testRoles);
        when(sysMenuMapper.selectMenusByUserId(1L)).thenReturn(testMenus);

        try (MockedStatic<StpUtil> mockedStatic = mockStatic(StpUtil.class)) {
            mockedStatic.when(StpUtil::getLoginIdAsLong).thenReturn(1L);

            UserInfoVO result = authService.getUserInfo();

            assertNotNull(result);
            assertEquals("admin", result.getUsername());
            assertEquals("超级管理员", result.getNickname());
            assertEquals("admin@cloudgovern.com", result.getEmail());
            assertTrue(result.getRoles().contains("admin"));
            assertTrue(result.getPermissions().contains("system:user:list"));
        }
    }

    @Test
    void testGetUserInfo_UserNotFound() {
        when(sysUserMapper.selectById(1L)).thenReturn(null);

        try (MockedStatic<StpUtil> mockedStatic = mockStatic(StpUtil.class)) {
            mockedStatic.when(StpUtil::getLoginIdAsLong).thenReturn(1L);

            BusinessException exception = assertThrows(BusinessException.class, () -> {
                authService.getUserInfo();
            });

            assertEquals(ErrorCode.UNAUTHORIZED.getCode(), exception.getCode());
        }
    }

    @Test
    void testGetUserRoles() {
        when(sysRoleMapper.selectRolesByUserId(1L)).thenReturn(testRoles);

        List<String> roles = authService.getUserRoles(1L);

        assertNotNull(roles);
        assertEquals(2, roles.size());
        assertTrue(roles.contains("admin"));
        assertTrue(roles.contains("user"));
    }

    @Test
    void testGetUserRoles_FilterDisabledRoles() {
        SysRole disabledRole = new SysRole();
        disabledRole.setId(3L);
        disabledRole.setRoleName("访客");
        disabledRole.setRoleKey("guest");
        disabledRole.setStatus(0); // 禁用状态
        testRoles.add(disabledRole);

        when(sysRoleMapper.selectRolesByUserId(1L)).thenReturn(testRoles);

        List<String> roles = authService.getUserRoles(1L);

        assertNotNull(roles);
        assertEquals(2, roles.size()); // 只包含启用的角色
        assertFalse(roles.contains("guest"));
    }

    @Test
    void testGetUserPermissions() {
        when(sysMenuMapper.selectMenusByUserId(1L)).thenReturn(testMenus);

        List<String> permissions = authService.getUserPermissions(1L);

        assertNotNull(permissions);
        assertEquals(2, permissions.size());
        assertTrue(permissions.contains("system:user:list"));
        assertTrue(permissions.contains("system:role:list"));
    }

    @Test
    void testGetUserPermissions_FilterNullPerms() {
        SysMenu menuWithoutPerms = new SysMenu();
        menuWithoutPerms.setId(3L);
        menuWithoutPerms.setMenuName("无权限菜单");
        menuWithoutPerms.setPerms(null);
        menuWithoutPerms.setStatus(1);
        testMenus.add(menuWithoutPerms);

        when(sysMenuMapper.selectMenusByUserId(1L)).thenReturn(testMenus);

        List<String> permissions = authService.getUserPermissions(1L);

        assertNotNull(permissions);
        assertEquals(2, permissions.size()); // 不包含空权限
    }

    @Test
    void testLogout() {
        try (MockedStatic<StpUtil> mockedStatic = mockStatic(StpUtil.class)) {
            mockedStatic.when(StpUtil::getLoginIdAsLong).thenReturn(1L);
            mockedStatic.when(StpUtil::logout).thenAnswer(invocation -> null);

            authService.logout();

            mockedStatic.verify(StpUtil::getLoginIdAsLong);
            mockedStatic.verify(StpUtil::logout);
        }
    }

    private cn.dev33.satoken.stp.SaTokenInfo createMockTokenInfo() {
        cn.dev33.satoken.stp.SaTokenInfo tokenInfo = new cn.dev33.satoken.stp.SaTokenInfo();
        tokenInfo.setTokenValue("mock-token-" + System.currentTimeMillis());
        return tokenInfo;
    }
}
