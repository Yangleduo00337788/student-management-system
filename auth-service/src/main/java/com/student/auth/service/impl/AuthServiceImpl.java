package com.student.auth.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import com.student.auth.dto.LoginDTO;
import com.student.auth.dto.PasswordDTO;
import com.student.auth.dto.ProfileUpdateDTO;
import com.student.auth.dto.RegisterDTO;
import com.student.auth.entity.SysPermission;
import com.student.auth.entity.SysUser;
import com.student.auth.entity.SysUserRole;
import com.student.auth.mapper.SysUserMapper;
import com.student.auth.service.AuthService;
import com.student.auth.vo.LoginVO;
import com.student.auth.vo.MenuVO;
import com.student.auth.vo.UserInfoVO;
import com.student.common.core.exception.BusinessException;
import com.student.common.core.util.SpringContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOneByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .eq("username", dto.getUsername())
                        .eq("deleted", 0));
        if (user == null) {
            throw BusinessException.of("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw BusinessException.of("账号已被禁用");
        }
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw BusinessException.of("用户名或密码错误");
        }

        List<String> roles = sysUserMapper.selectUserRoles(user.getId());
        List<String> permissions = sysUserMapper.selectUserPermissions(user.getId());

        StpUtil.login(user.getId(), SaLoginModel.create()
                .setDevice("PC")
                .setExtra("userId", user.getId())
                .setExtra("username", user.getUsername())
                .setExtra("realName", user.getRealName())
                .setExtra("userType", user.getUserType())
                .setExtra("roles", new ArrayList<>(roles))
                .setExtra("permissions", new ArrayList<>(permissions)));
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        List<MenuVO> menus = buildMenuTree(user.getId());

        return LoginVO.builder()
                .token(tokenInfo.getTokenValue())
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .avatar(user.getAvatar())
                .userType(user.getUserType())
                .roles(roles)
                .permissions(permissions)
                .menus(menus)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        long count = sysUserMapper.selectCountByQuery(
                com.mybatisflex.core.query.QueryWrapper.create()
                        .eq("username", dto.getUsername())
                        .eq("deleted", 0));
        if (count > 0) {
            throw BusinessException.conflict("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setUserType(dto.getUserType());
        user.setStatus(1);
        sysUserMapper.insert(user);

        Long roleId = dto.getUserType() == 1 ? 3L : 2L;
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(roleId);
        SpringContextHolder.getBean(com.student.auth.mapper.SysUserRoleMapper.class).insert(userRole);
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public LoginVO refreshToken() {
        StpUtil.renewTimeout(1800);
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectOneById(userId);
        if (user == null) {
            throw BusinessException.notFound();
        }

        List<String> roles = sysUserMapper.selectUserRoles(userId);
        List<String> permissions = sysUserMapper.selectUserPermissions(userId);
        List<MenuVO> menus = buildMenuTree(userId);

        return LoginVO.builder()
                .token(tokenInfo.getTokenValue())
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .avatar(user.getAvatar())
                .userType(user.getUserType())
                .roles(roles)
                .permissions(permissions)
                .menus(menus)
                .build();
    }

    @Override
    public UserInfoVO getUserInfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectOneById(userId);
        if (user == null) {
            throw BusinessException.notFound();
        }
        List<String> roles = sysUserMapper.selectUserRoles(userId);
        List<String> permissions = sysUserMapper.selectUserPermissions(userId);
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setUserType(user.getUserType());
        vo.setRoles(roles);
        vo.setPermissions(permissions);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(ProfileUpdateDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectOneById(userId);
        if (user == null) {
            throw BusinessException.notFound();
        }
        if (dto.getRealName() != null) user.setRealName(dto.getRealName());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getAvatar() != null) user.setAvatar(dto.getAvatar());
        sysUserMapper.update(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordDTO dto) {
        long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectOneById(userId);
        if (user == null) {
            throw BusinessException.notFound();
        }
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            throw BusinessException.of("原密码错误");
        }
        user.setPassword(BCrypt.hashpw(dto.getNewPassword()));
        sysUserMapper.update(user);
    }

    private List<MenuVO> buildMenuTree(Long userId) {
        List<SysPermission> allPermissions = SpringContextHolder
                .getBean(com.student.auth.mapper.SysPermissionMapper.class)
                .selectAllPermissions();
        if (allPermissions == null || allPermissions.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysPermission> tree = allPermissions.stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0)
                .sorted(Comparator.comparingInt(SysPermission::getSortOrder))
                .toList();
        return tree.stream().map(p -> convertToMenuVO(p, allPermissions)).collect(Collectors.toList());
    }

    private MenuVO convertToMenuVO(SysPermission p, List<SysPermission> all) {
        MenuVO vo = new MenuVO();
        vo.setId(p.getId());
        vo.setName(p.getName());
        vo.setPermission(p.getPermission());
        vo.setType(p.getType());
        vo.setPath(p.getPath());
        vo.setComponent(p.getComponent());
        vo.setIcon(p.getIcon());
        vo.setSortOrder(p.getSortOrder());
        vo.setVisible(p.getVisible());
        List<MenuVO> children = all.stream()
                .filter(c -> c.getParentId() != null && c.getParentId().equals(p.getId()))
                .sorted(Comparator.comparingInt(SysPermission::getSortOrder))
                .map(c -> convertToMenuVO(c, all))
                .collect(Collectors.toList());
        vo.setChildren(children);
        return vo;
    }
}
