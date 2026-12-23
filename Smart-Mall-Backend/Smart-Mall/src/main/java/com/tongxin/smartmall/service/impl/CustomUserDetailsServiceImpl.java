package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.AuthConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.entity.Role;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.mapper.authMapper.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title: CustomUserDetailsServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/1/26 11:05
 * @Description: 加载用户详情类（暂不使用，本项目使用自定义登录流程操作）
 */
@Service
public class CustomUserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private AuthRepository authRepository;
	@Autowired
	private RoleRepository roleRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// 查询用户
		User user = authRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException(
						ServiceExMessages.USER_NOT_FOUND + username
				));

		// 查询用户的所有角色（通过 UserRole 关联）
		List<Role> roles = roleRepository.findRolesByUserId(user.getId());

		// 将角色 code 转换为 Spring Security 的 GrantedAuthority
		// 其中：Spring Security 默认要求角色以 "ROLE_" 开头
		List<GrantedAuthority> authorities = roles.stream()
				.map(role -> new SimpleGrantedAuthority(
						AuthConstant.Role.ROLE_ + role.getRoleCode()
				))
				.collect(Collectors.toList());

		// 构建 UserDetails
		return org.springframework.security.core.userdetails.User.builder()
				.username(user.getUsername())
				.password(user.getPassword())
				.authorities(authorities)
				.disabled(user.getStatus() == 0) // status=0 表示禁用
				.accountExpired(false)
				.accountLocked(false)
				.credentialsExpired(false)
				.build();
	}
}
