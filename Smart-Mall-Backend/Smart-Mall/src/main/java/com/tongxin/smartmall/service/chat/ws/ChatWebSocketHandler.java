package com.tongxin.smartmall.service.chat.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.domain.vo.chat.ChatWsMessageVo;
import com.tongxin.smartmall.service.chat.ChatStreamEmitter;
import com.tongxin.smartmall.service.chat.impl.ChatStreamingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

	private final ObjectMapper objectMapper;
	private final ChatStreamingService chatStreamingService;
	private final ChatWebSocketSessionRegistry sessionRegistry;

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		Long userId = getUserId(session);
		if (userId == null) {
			session.close(CloseStatus.NOT_ACCEPTABLE);
			return;
		}
		sessionRegistry.register(userId, session);
		send(session, ChatWsMessageVo.builder()
				.type("connected")
				.count(sessionRegistry.getUnreadCount(userId))
				.build());
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		Long userId = getUserId(session);
		if (userId == null) {
			session.close(CloseStatus.NOT_ACCEPTABLE);
			return;
		}

		ChatWsMessageVo incoming;
		try {
			incoming = objectMapper.readValue(message.getPayload(), ChatWsMessageVo.class);
		} catch (Exception e) {
			sendError(session, "无效的消息格式");
			return;
		}

		if (incoming.getType() == null) {
			sendError(session, "缺少消息类型");
			return;
		}

		switch (incoming.getType()) {
			case "ping" -> send(session, ChatWsMessageVo.builder().type("pong").build());
			case "chat:focus" -> {
				sessionRegistry.setFocused(userId, true);
				sendUnreadCount(session, userId);
			}
			case "chat:blur" -> sessionRegistry.setFocused(userId, false);
			case "chat:send" -> handleChatSend(session, userId, incoming);
			default -> sendError(session, "不支持的消息类型: " + incoming.getType());
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		Long userId = getUserId(session);
		if (userId != null) {
			sessionRegistry.unregister(userId, session);
		}
	}

	private void handleChatSend(WebSocketSession session, Long userId, ChatWsMessageVo incoming) {
		if (incoming.getContent() == null || incoming.getContent().isBlank()) {
			sendError(session, "消息内容不能为空");
			return;
		}

		ChatSendBo bo = new ChatSendBo();
		bo.setUserId(userId);
		bo.setChatId(incoming.getChatId());
		bo.setContent(incoming.getContent());
		bo.setProductId(incoming.getProductId());
		bo.setOrderNo(incoming.getOrderNo());

		chatStreamingService.sendStreaming(bo, new ChatStreamEmitter() {
			@Override
			public void onDelta(String chunk) {
				sendSafely(session, ChatWsMessageVo.builder()
						.type("chat:delta")
						.chatId(incoming.getChatId())
						.content(chunk)
						.build());
			}

			@Override
			public void onDone(ChatReplyVo reply) {
				sendSafely(session, ChatWsMessageVo.builder()
						.type("chat:done")
						.chatId(reply.getChatId())
						.reply(reply.getReply())
						.cacheHitType(reply.getCacheHitType() != null ? reply.getCacheHitType().name() : "NONE")
						.recommendations(reply.getRecommendations())
						.build());
				int unread = sessionRegistry.incrementUnreadIfBlurred(userId);
				if (unread > 0) {
					WebSocketSession active = sessionRegistry.getSession(userId);
					if (active != null) {
						sendSafely(active, ChatWsMessageVo.builder()
								.type("unread:count")
								.count(unread)
								.build());
					}
				}
			}

			@Override
			public void onError(String message) {
				sendError(session, message);
			}
		});
	}

	private void sendUnreadCount(WebSocketSession session, Long userId) {
		sendSafely(session, ChatWsMessageVo.builder()
				.type("unread:count")
				.count(sessionRegistry.getUnreadCount(userId))
				.build());
	}

	private void sendError(WebSocketSession session, String message) {
		sendSafely(session, ChatWsMessageVo.builder()
				.type("chat:error")
				.message(message)
				.build());
	}

	private void send(WebSocketSession session, ChatWsMessageVo payload) throws IOException {
		synchronized (session) {
			if (session.isOpen()) {
				session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
			}
		}
	}

	private void sendSafely(WebSocketSession session, ChatWsMessageVo payload) {
		try {
			send(session, payload);
		} catch (IOException e) {
			log.warn("WebSocket 发送失败: {}", e.getMessage());
		}
	}

	private Long getUserId(WebSocketSession session) {
		Object userId = session.getAttributes().get(ChatWebSocketSessionRegistry.ATTR_USER_ID);
		if (userId instanceof Long id) {
			return id;
		}
		if (userId instanceof Number number) {
			return number.longValue();
		}
		return null;
	}
}
