package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.entity.Role;

import java.util.List;

/**
 * @Title: UserService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/2 11:25
 * @Description: 用户服务接口
 */
public interface UserService {

    /**
     * 根据用户ID获取用户的所有角色
     * @param userId 用户ID
     * @return 用户的角色列表
     */
    List<Role> getRolesByUserId(Long userId);

    /**
     * 根据用户ID获取用户的主要角色
     * @param userId 用户ID
     * @return 用户的主要角色代码
     */
    String getMainRoleByUserId(Long userId);
}