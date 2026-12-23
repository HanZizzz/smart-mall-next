package com.tongxin.smartmall.service.chat.ws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class ChatWebSocketSessionRegistry {

	public static final String ATTR_USER_ID = "userId";

	private final Map<Long, WebSocketSession> sessions = new ConcurrentHashMap<>();
	private final Map<Long, AtomicInteger> unreadCounts = new ConcurrentHashMap<>();
	private final Map<Long, Boolean> focused = new ConcurrentHashMap<>();

	public void register(Long userId, WebSocketSession session) {
		WebSocketSession previous = sessions.put(userId, session);
		if (previous != null && previous.isOpen() && previous != session) {
			try {
				previous.close(CloseStatus.NORMAL.withReason("replaced"));
			} catch (IOException e) {
				log.debug("关闭旧 WebSocket 失败 userId={}", userId);
			}
		}
		focused.putIfAbsent(userId, Boolean.TRUE);
		unreadCounts.putIfAbsent(userId, new AtomicInteger(0));
	}

	public void unregister(Long userId, WebSocketSession session) {
		WebSocketSession current = sessions.get(userId);
		if (current == session) {
			sessions.remove(userId);
		}
	}

	public WebSocketSession getSession(Long userId) {
		return sessions.get(userId);
	}

	public void setFocused(Long userId, boolean isFocused) {
		focused.put(userId, isFocused);
		if (isFocused) {
			unreadCounts.computeIfAbsent(userId, id -> new AtomicInteger(0)).set(0);
		}
	}

	public int incrementUnreadIfBlurred(Long userId) {
		if (Boolean.TRUE.equals(focused.get(userId))) {
			return 0;
		}
		return unreadCounts.computeIfAbsent(userId, id -> new AtomicInteger(0)).incrementAndGet();
	}

	public int getUnreadCount(Long userId) {
		AtomicInteger counter = unreadCounts.get(userId);
		return counter == null ? 0 : counter.get();
	}
}
