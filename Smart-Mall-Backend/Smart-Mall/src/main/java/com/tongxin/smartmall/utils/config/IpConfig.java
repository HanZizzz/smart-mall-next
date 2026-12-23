package com.tongxin.smartmall.utils.config;

import lombok.extern.slf4j.Slf4j;

/**
 * @Title: IpConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils.config
 * @Date: 2026/1/24 19:21
 * @Description: Ip工具配置类
 */
public class IpConfig {

	// 常见的代理IP请求头（Nginx/APACHE/网关）
	public static final String[] IP_HEADERS = {
			"X-Forwarded-For",
			"X-Real-IP",
			"Proxy-Client-IP",
			"WL-Proxy-Client-IP",
			"HTTP_CLIENT_IP",
			"HTTP_X_FORWARDED_FOR"
	};

	// 本地回环地址ipv4
	public static final String LOCALHOST_IPV4 = "127.0.0.1";

	// 本地回环地址ipv6
	public static final String LOCALHOST_IPV6 = "0:0:0:0:0:0:0:1";

	public static final String UNKNOWN = "unknown";
}
