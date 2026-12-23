package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.model.TokenSessionModel;

import java.util.Set;

/**
 * @Title: TokenWhitelistService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/2 22:07
 * @Description: Redis 白名单服务接口
 */
public interface TokenWhitelistService {

    /**
     * 将 Token 加入白名单（登录时调用）
     */
    void addTokenToWhitelist(String token, TokenSessionModel session);

    /**
     * 从白名单移除 Token（登出时调用）
     */
    void removeTokenFromWhitelist(String token, Long userId);

    /**
     * 获取 Token 对应的会话信息（过滤器中使用）
     */
    TokenSessionModel getSessionByToken(String token);

    /**
     * 获取用户所有活跃 Token（用于踢掉其他设备）
     */
    Set<String> getActiveTokensByUserId(Long userId);

    /**
     * 踢掉用户除当前 Token 外的所有会话
     */
    void kickOtherSessions(Long userId, String currentToken);
}
