package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.AuthConstant;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: SecurityExpressionUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/2/5 23:59
 * @Description: 安全表达式工具类
 */
@Component
//@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityExpressionUtil {
	/**
	 * 通用方法：获取当前登录用户的角色列表（会去掉 ROLE_ 前缀）
	 * @return 角色码列表，未登录/无角色返回空列表（非null，避免NPE）
	 */
	public List<String> getCurrentUserRoles() {
		// 获取当前认证信息
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		// 过滤匿名用户和未认证用户
		if (authentication == null ||
				authentication instanceof AnonymousAuthenticationToken ||
				!authentication.isAuthenticated()) {
			return Collections.emptyList();
		}

		// 提取角色并去掉 ROLE_ 前缀
		return authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority) // 获取带ROLE_的权限字符串
				.map(role -> role.replace(AuthConstant.Role.ROLE_, "")) // 移除前缀
				.filter(role -> !role.isBlank()) // 过滤空角色
				.collect(Collectors.toList());
	}

	/**
	 * 通用方法：校验当前用户是否拥有指定角色列表中的【任意一个】角色
	 * @param targetRoles 目标角色列表（无 ROLE_ 前缀）
	 * @return true=拥有任意一个，false=未拥有/未登录
	 */
	public boolean hasAnyRole(Collection<String> targetRoles) {
		// 空列表直接返回false
		if (Objects.isNull(targetRoles) || targetRoles.isEmpty()) {
			return false;
		}
		// 获取当前用户角色
		List<String> currentRoles = getCurrentUserRoles();
		// 校验是否有交集
		return currentRoles.stream().anyMatch(targetRoles::contains);
	}

	/**
	 * 通用方法：校验当前用户是否拥有指定角色列表中的【所有】角色
	 * @param targetRoles 目标角色列表（无 ROLE_ 前缀）
	 * @return true=拥有所有，false=缺少任意一个/未登录
	 */
	public boolean hasAllRoles(Collection<String> targetRoles) {
		if (Objects.isNull(targetRoles) || targetRoles.isEmpty()) {
			return false;
		}
		List<String> currentRoles = getCurrentUserRoles();
		Set<String> currentRoleSet = new HashSet<>(currentRoles);
		// 校验目标列表是否全包含在当前角色中
		return currentRoleSet.containsAll(targetRoles);
	}

	// ====================== 权限（Authority）相关通用方法 ======================

	/**
	 * 通用方法：获取当前登录用户的【原生权限字符串列表】（含Role/Permission，不做任何处理）
	 * @return 原生权限列表，未登录/匿名返回空列表（非null）
	 */
	public List<String> getCurrentUserAuthorities() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null ||
				authentication instanceof AnonymousAuthenticationToken ||
				!authentication.isAuthenticated()) {
			return Collections.emptyList();
		}
		// 直接提取原生权限字符串，不做任何前缀处理
		return authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(auth -> !auth.isBlank())
				.collect(Collectors.toList());
	}

	/**
	 * 通用方法：校验当前用户是否拥有指定权限列表中的【任意一个】权限
	 * @param targetAuthorities 目标权限列表（原生字符串，如user:view、ROLE_ADMIN）
	 * @return true=拥有任意一个，false=未拥有/未登录
	 */
	public boolean hasAnyAuthority(Collection<String> targetAuthorities) {
		if (Objects.isNull(targetAuthorities) || targetAuthorities.isEmpty()) {
			return false;
		}
		List<String> currentAuthorities = getCurrentUserAuthorities();
		return currentAuthorities.stream().anyMatch(targetAuthorities::contains);
	}

	/**
	 * 通用方法：校验当前用户是否拥有指定权限列表中的【所有】权限
	 * @param targetAuthorities 目标权限列表（原生字符串）
	 * @return true=拥有所有，false=缺少任意一个/未登录
	 */
	public boolean hasAllAuthorities(Collection<String> targetAuthorities) {
		if (Objects.isNull(targetAuthorities) || targetAuthorities.isEmpty()) {
			return false;
		}
		List<String> currentAuthorities = getCurrentUserAuthorities();
		Set<String> currentAuthSet = new HashSet<>(currentAuthorities);
		return currentAuthSet.containsAll(targetAuthorities);
	}

	// ====================== 业务专属方法 ======================

	/**
	 * 业务方法：校验用户是否拥有可注册角色中的任意一个
	 */
	public boolean hasAnyRegisterableRole() {
		return hasAnyRole(AuthConstant.Role.REGISTERABLE_ROLE_LIST);
	}

	/**
	 * 业务方法：校验用户是否拥有管理员角色中的任意一个
	 */
	public boolean hasAnyAdminRole(){ return hasAnyRole(AuthConstant.Role.ADMIN_LIST); }

	/**
	 * 业务方法：校验用户是否拥有有效角色中的任意一个
	 */
	public boolean hasAnyValidRole() {
		return hasAnyRole(AuthConstant.Role.VALID_ROLE_LIST);
	}

	/**
	 * 业务方法：校验用户是否是超级管理员
	 */
	public boolean isSuperAdmin() {
		return hasAnyRole(Collections.singletonList(AuthConstant.Role.SUPER_ADMIN));
	}

	/**
	 * 业务方法：校验用户是否是平台管理员
	 */
	public boolean isAdmin() {
		return hasAnyRole(Collections.singletonList(AuthConstant.Role.ADMIN));
	}

	/**
	 * 业务方法：校验用户是否是商家
	 */
	public boolean isMerchant() {
		return hasAnyRole(Collections.singletonList(AuthConstant.Role.MERCHANT));
	}

	/**
	 * 业务方法：校验用户是否有商品可操作角色
	 */
	public boolean isProductOperable() {return hasAnyRole(AuthConstant.Role.PRODUCT_OPERABLE_LIST);}

//	/**
//	 * 业务方法：校验用户是否有商品可操作角色
//	 */
//	public boolean isProductOperable() {return hasAnyRole(AuthConstant.Role.PRODUCT_OPERABLE_LIST);}
}
