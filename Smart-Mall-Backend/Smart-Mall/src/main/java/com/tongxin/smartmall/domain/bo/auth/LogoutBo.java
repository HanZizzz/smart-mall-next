package com.tongxin.smartmall.domain.bo.auth;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: LogoutBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo
 * @Date: 2026/2/4 15:16
 * @Description: 退出登录Bo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogoutBo {
	private HttpServletRequest request;
	private String ip;
}
