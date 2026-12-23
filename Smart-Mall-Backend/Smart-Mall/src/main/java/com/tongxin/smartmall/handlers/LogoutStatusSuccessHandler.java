package com.tongxin.smartmall.handlers;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.IpUtil;
import com.tongxin.smartmall.utils.RedisUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * @Title: LogoutStatusSuccessHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/2/3 12:23
 * @Description: 登出状态处理器（用于清理 Redis 白名单）
 */
@Slf4j
@Component
public class LogoutStatusSuccessHandler implements LogoutSuccessHandler {

	@Autowired
	private RedisUtil redisUtil;
	@Autowired
	private TokenWhitelistService tokenWhitelistService;

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		String bearerToken = request.getHeader(BizConstant.Auth.AUTHORIZATION);
		String token = null;
		// 从 Authorization 头提取 Token
		if (StringUtils.hasText(bearerToken) &&
				bearerToken.startsWith(BizConstant.Auth.BEARER)) {
			token = bearerToken.substring(
					BizConstant.Auth.BEARER_LENGTH);
		} else {
			log.info("无token请求尝试退出登录，IP：{}", IpUtil.getRealIp(request));
		}

		// 如果有 Token，从白名单移除
		if (StringUtils.hasText(token)) {
			TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
			if (session != null) {
				tokenWhitelistService
						.removeTokenFromWhitelist(token, session.getUserId());

				log.info("用户退出登录，session：{}，当前IP：{}", session, IpUtil.getRealIp(request));
			}
		}

//		// 返回 JSON 响应（避免默认重定向）
		response.setStatus(HttpResponseStatus.OK.value());
		response.setContentType(BizConstant.MediaType.APPLICATION_JSON);
		response.setCharacterEncoding(CharEncoding.UTF_8);
		response.getWriter().write(
				HttpResponseEntity
						.status(HttpResponseStatus.OK)
						.build().toJsonStr()
		);
	}
}
