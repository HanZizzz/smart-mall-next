package com.tongxin.smartmall.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Title: TokenSessionModel
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.model
 * @Date: 2026/2/2 22:04
 * @Description: Token 元信息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenSessionModel {
	private Long userId;
	private String username;
	private List<String> roles;
	private List<String> permissions;
	private String ip;
	private String userAgent; // 设备/浏览器信息
	private long loginTime;
	private long expireTime; // 与 JWT 过期时间一致
}
