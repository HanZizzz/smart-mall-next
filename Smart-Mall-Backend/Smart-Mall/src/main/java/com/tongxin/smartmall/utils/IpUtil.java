package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.utils.config.IpConfig;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import static com.tongxin.smartmall.utils.config.IpConfig.IP_HEADERS;

/**
 * @Title: IpUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/24 16:58
 * @Description: IP地址工具类（通用，可全局复用）
 */
//@Slf4j
public class IpUtil {

	/**
	 * 获取客户端真实IP
	 */
	public static String getRealIp(HttpServletRequest request){
		if (request == null){
			return IpConfig.UNKNOWN;
		}

		String ip = null;
		// 从代理请求头中获取真实IP
		for (String header : IP_HEADERS) {
			ip = request.getHeader(header);
			if (isValidIp(ip)) {
				// X-Forwarded-For可能有多个IP（逗号分隔），取第一个非unknown的
				if (ip.contains(",")) {
					ip = ip.split(",")[0].trim();
				}
				break;
			}
		}

		// 若代理头无值，取原生IP
		if (!isValidIp(ip)) {
			ip = request.getRemoteAddr();
			// 本地环境/内网IP处理
			if (IpConfig.LOCALHOST_IPV6.equals(ip) || IpConfig.LOCALHOST_IPV4.equals(ip)) {
				ip = IpConfig.LOCALHOST_IPV4;
			}
		}
//		log.debug("获取客户端IP：{}", ip);
		return ip;
	}


	/**
	 * 校验IP是否有效（非空、非unknown）
	 */
	private static boolean isValidIp(String ip) {
		return StringUtils.isNotBlank(ip) && !IpConfig.UNKNOWN.equalsIgnoreCase(ip);
	}
}
