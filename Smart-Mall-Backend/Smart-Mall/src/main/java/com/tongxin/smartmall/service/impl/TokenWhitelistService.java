package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Title: TokenWhitelistService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/2 22:07
 * @Description: Redis 白名单服务
 */
@Service
@RequiredArgsConstructor
public class TokenWhitelistService implements com.tongxin.smartmall.service.TokenWhitelistService {

	@Autowired
	private RedisUtil redisUtil;

	/**
	 * 将 Token 加入白名单（登录时调用）
	 */
	public void addTokenToWhitelist(String token, TokenSessionModel session) {
		if (token == null || session == null
				|| session.getUserId() == null) {
			return;
		}
		// token键
		String[] tokenKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.TOKEN,
				token
		};
		// 用户id键
		String[] userTokensKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.USER,
				String.valueOf(session.getUserId())
		};

		// 存储Token到Session映射
		redisUtil.set(
				RedisUtil.RedisType.AUTH,
				tokenKey,
				session,
				BizConstant.Auth.LOGIN_EXPIRE,
				BizConstant.Auth.LOGIN_EXPIRE_UNIT
		);

		// 将Token加入用户Token set
		redisUtil.sAdd(
				RedisUtil.RedisType.AUTH,
				userTokensKey,
				token
		);
		// 设置过期时间
		redisUtil.expire(
				RedisUtil.RedisType.AUTH,
				userTokensKey,
				BizConstant.Auth.LOGIN_EXPIRE,
				BizConstant.Auth.LOGIN_EXPIRE_UNIT
		);

	}

	/**
	 * 从白名单移除 Token（登出时调用）
	 */
	public void removeTokenFromWhitelist(String token, Long userId) {
		if (token == null || userId == null) return;

		String[] tokenKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.TOKEN,
				token
		};
		String[] userTokensKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.USER,
				String.valueOf(userId)
		};

		// 删除 Token 本身
		redisUtil.delete(
				RedisUtil.RedisType.AUTH,
				tokenKey
		);
		// 从用户 Token 集合中移除
		redisUtil.sRemove(
				RedisUtil.RedisType.AUTH,
				userTokensKey,
				token
		);
	}

	/**
	 * 获取 Token 对应的会话信息（过滤器中使用）
	 */
	public TokenSessionModel getSessionByToken(String token) {
		if (token == null) return null;
		String[] tokenKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.TOKEN,
				token
		};
		Object obj = redisUtil.get(RedisUtil.RedisType.AUTH, tokenKey);
		if (obj instanceof TokenSessionModel) {
			return (TokenSessionModel) obj;
		}
		return null; // 待考虑抛异常
	}

	/**
	 * 获取用户所有活跃 Token（用于踢掉其他设备）
	 */
	public Set<String> getActiveTokensByUserId(Long userId) {
		if (userId == null) return Collections.emptySet();

		String[] userTokensKey = {
				BizConstant.Auth.WHITE_LIST,
				BizConstant.Auth.USER,
				String.valueOf(userId)
		};
		Set<Object> rawTokens = redisUtil.sMembers(RedisUtil.RedisType.AUTH, userTokensKey);
		if (rawTokens == null || rawTokens.isEmpty()) {
			return Collections.emptySet();
		}
		return rawTokens.stream()
				.map(Object::toString)
				.collect(Collectors.toSet());
	}

	/**
	 * 踢掉用户除当前 Token 外的所有会话
	 */
	public void kickOtherSessions(Long userId, String currentToken) {
		if (userId == null || currentToken == null) return;

		Set<String> activeTokens = getActiveTokensByUserId(userId);
		for (String token : activeTokens) {
			if (!currentToken.equals(token)) {
				removeTokenFromWhitelist(token, userId);
			}
		}
	}
}
