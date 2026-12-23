package com.tongxin.smartmall.handlers;

import com.tongxin.smartmall.common.constants.AuthConstant;
import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Title: JwtAuthenticationFilter
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/2/3 11:16
 * @Description: JWT白名单认证过滤器
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final TokenWhitelistService tokenWhitelistService;

	@Override
	protected void doFilterInternal(HttpServletRequest request,
									HttpServletResponse response,
									FilterChain filterChain) throws ServletException, IOException {

		String token = ExtractTokenUtil.extractToken(request);

		if (token == null) {
			filterChain.doFilter(request, response);
			return;
		}

		// 验证 JWT 签名和结构（快速失败）
		if (!jwtUtil.validateToken(token)) {
			filterChain.doFilter(request, response);
			return;
		}

		// 检查是否在白名单中
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		if (session == null) {
			// Token 不存在于白名单视为无效（已登出或过期）
			filterChain.doFilter(request, response);
			return;
		}

		// 同时加载角色（用于 hasRole）和权限（用于 hasAuthority）
		List<GrantedAuthority> authorities = new ArrayList<>();

		// 构建 SecurityContext
//		List<GrantedAuthority> authorities = session.getRoles().stream()
//				.map(role -> new SimpleGrantedAuthority(
//						AuthConstant.Role.ROLE_ + role
//				))
//				.collect(Collectors.toList());

		// 添加角色（带 ROLE_ 前缀，支持 hasRole("USER")）
		if (session.getRoles() != null) {
			authorities.addAll(
					session.getRoles().stream()
							.map(role -> new SimpleGrantedAuthority(
									AuthConstant.Role.ROLE_ + role
							))
							.toList()
			);
		}

		// 添加权限码（支持 hasAuthority("user:view")）
		if (session.getPermissions() != null) {
			authorities.addAll(
					session.getPermissions().stream()
							.map(SimpleGrantedAuthority::new)
							.toList()
			);
		}

		UserDetails userDetails = User.builder()
				.username(session.getUsername())
				.password("")// JWT 无密码
				.authorities(authorities)
				.build();

		UsernamePasswordAuthenticationToken authToken =
				new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
		SecurityContextHolder.getContext().setAuthentication(authToken);

		filterChain.doFilter(request, response);
	}
}
