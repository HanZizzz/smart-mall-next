package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.BizConstant;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @Title: ExtractTokenUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/2/4 15:09
 * @Description: 提取token工具类
 */
public class ExtractTokenUtil {
	/**
	 * 从请求头中提取出token
	 * @param request http请求
	 * @return token
	 */
	public static String extractToken(HttpServletRequest request) {
		String bearerToken = request.getHeader(BizConstant.Auth.AUTHORIZATION);
		if (bearerToken != null && bearerToken.startsWith(BizConstant.Auth.BEARER)) {
			return bearerToken.substring(BizConstant.Auth.BEARER_LENGTH);
		}
		return null;
	}
}
