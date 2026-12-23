package com.tongxin.smartmall.handlers;

import com.tongxin.smartmall.common.constants.BizConstant;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @Title: UnAuthorizedHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/2/2 21:06
 * @Description: 未认证处理器（401）
 */
@Slf4j
@Service
public class UnAuthorizedHandler implements AuthenticationEntryPoint {
	@Override
	public void commence(HttpServletRequest request,
						 HttpServletResponse response,
						 AuthenticationException authException
	) throws IOException, ServletException {
		log.error("Unauthorized error: {}", authException.getMessage());
		// 返回401
		response.setStatus(HttpResponseStatus.UNAUTHORIZED.value());
		response.setCharacterEncoding(CharEncoding.UTF_8);
		response.setContentType(BizConstant.MediaType.APPLICATION_JSON);
		response.getWriter().write(
				HttpResponseEntity
						.status(HttpResponseStatus.UNAUTHORIZED)
						.build().toJsonStr()
		);

	}
}