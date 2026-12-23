package com.tongxin.smartmall.service.chat.ws;

import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ChatWebSocketAuthInterceptor implements HandshakeInterceptor {

	private final TokenWhitelistService tokenWhitelistService;

	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
								 WebSocketHandler wsHandler, Map<String, Object> attributes) {
		if (!(request instanceof ServletServerHttpRequest servletRequest)) {
			return false;
		}
		String token = servletRequest.getServletRequest().getParameter("token");
		if (token == null || token.isBlank()) {
			return false;
		}
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		if (session == null || session.getUserId() == null) {
			return false;
		}
		attributes.put(ChatWebSocketSessionRegistry.ATTR_USER_ID, session.getUserId());
		return true;
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
							   WebSocketHandler wsHandler, Exception exception) {
		// no-op
	}
}
