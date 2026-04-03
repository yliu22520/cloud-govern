package com.cloud.govern.auth.service;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证服务
 *
 * @author cloud-govern
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;

    /**
     * 登录
     *
     * @param dto 登录请求
     * @return 登录响应
     */
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, dto.getUsername())
        );

        if (user == null) {
            throw new BusinessException(ErrorCode.LOGIN_ERROR);
        }

        // 校验密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_ERROR);
        }

        // 校验状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }

        // 登录
        StpUtil.login(user.getId());

        // 获取 Token 信息
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        // 构建响应
        LoginVO vo = new LoginVO();
        vo.setAccessToken(tokenInfo.getTokenValue());
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());

        // 查询用户角色和权限
        List<String> roles = getUserRoles(user.getId());
        List<String> permissions = getUserPermissions(user.getId());
        vo.setRoles(roles);
        vo.setPermissions(permissions);

        log.info("用户登录成功：{}, 角色：{}", user.getUsername(), roles);
        return vo;
    }

    /**
     * 退出登录
     */
    public void logout() {
        Long userId = StpUtil.getLoginIdAsLong();
        StpUtil.logout();
        log.info("用户退出登录：{}", userId);
    }

    /**
     * 获取当前用户信息
     *
     * @return 用户信息
     */
    public UserInfoVO getUserInfo() {
        Long userId = StpUtil.getLoginIdAsLong();

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());

        // 查询用户角色和权限
        List<String> roles = getUserRoles(userId);
        List<String> permissions = getUserPermissions(userId);
        vo.setRoles(roles);
        vo.setPermissions(permissions);

        return vo;
    }

    /**
     * 根据用户 ID 获取角色列表
     *
     * @param userId 用户 ID
     * @return 角色标识列表
     */
    public List<String> getUserRoles(Long userId) {
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(userId);
        return roles.stream()
                .filter(role -> role.getStatus() == 1)
                .map(SysRole::getRoleKey)
                .collect(Collectors.toList());
    }

    /**
     * 根据用户 ID 获取权限列表
     *
     * @param userId 用户 ID
     * @return 权限标识列表
     */
    public List<String> getUserPermissions(Long userId) {
        List<SysMenu> menus = sysMenuMapper.selectMenusByUserId(userId);
        return menus.stream()
                .filter(menu -> menu.getStatus() == 1 && menu.getPerms() != null && !menu.getPerms().isEmpty())
                .map(SysMenu::getPerms)
                .distinct()
                .collect(Collectors.toList());
    }

}
