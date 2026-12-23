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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @Title: UnAccessDeniedHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.handlers
 * @Date: 2026/2/2 21:33
 * @Description: 权限不足处理器（403）
 */
@Slf4j
@Component
public class UnAccessDeniedHandler implements AccessDeniedHandler {
	@Override
	public void handle(HttpServletRequest request,
					   HttpServletResponse response,
					   AccessDeniedException accessDeniedException
	) throws IOException, ServletException {
		// 返回403
		log.error("Access denied: {}", accessDeniedException.getMessage());
		response.setStatus(HttpResponseStatus.FORBIDDEN.value());
		response.setCharacterEncoding(CharEncoding.UTF_8);
		response.setContentType(BizConstant.MediaType.APPLICATION_JSON);
		response.getWriter().write(
				HttpResponseEntity
						.status(HttpResponseStatus.FORBIDDEN)
						.build().toJsonStr()
		);
	}
}
