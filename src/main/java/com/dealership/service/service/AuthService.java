package com.dealership.service.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dealership.service.common.BusinessException;
import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.dto.LoginDTO;
import com.dealership.service.dto.LoginVO;
import com.dealership.service.entity.SysUser;
import com.dealership.service.mapper.SysUserMapper;
import com.dealership.service.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginVO login(LoginDTO loginDTO) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, loginDTO.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        List<String> roles = sysUserMapper.selectRoleCodesByUserId(user.getId());
        String rolesStr = String.join(",", roles);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), rolesStr);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setToken(token);
        vo.setRoles(rolesStr);

        return vo;
    }

    public SysUser getCurrentUser(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public List<String> getUserRoles(Long userId) {
        return sysUserMapper.selectRoleNamesByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public SysUser createUser(SysUser user) {
        SysUser existUser = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());
        sysUserMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    public PageResult<SysUser> getUserList(PageQuery query) {
        Page<SysUser> page = new Page<>(query.getCurrent(), query.getSize());
        Page<SysUser> result = sysUserMapper.selectPage(page,
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getDeleted, 0)
                        .orderByDesc(SysUser::getCreatedTime)
        );

        result.getRecords().forEach(u -> u.setPassword(null));

        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
    }
}
