package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.domain.entity.Role;
import com.tongxin.smartmall.mapper.authMapper.RoleRepository;
import com.tongxin.smartmall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Title: UserServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/2 11:25
 * @Description: 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final RoleRepository roleRepository;

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return roleRepository.findRolesByUserId(userId);
    }

    @Override
    public String getMainRoleByUserId(Long userId) {
        List<Role> roles = getRolesByUserId(userId);
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        
        // 优先返回管理员角色
        for (Role role : roles) {
            if ("SUPER_ADMIN".equals(role.getRoleCode())) {
                return role.getRoleCode();
            }
        }
        for (Role role : roles) {
            if ("ADMIN".equals(role.getRoleCode())) {
                return role.getRoleCode();
            }
        }
        
        // 否则返回第一个角色
        return roles.get(0).getRoleCode();
    }
}