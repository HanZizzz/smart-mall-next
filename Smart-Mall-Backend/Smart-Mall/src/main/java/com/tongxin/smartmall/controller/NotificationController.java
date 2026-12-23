package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.entity.UserNotification;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.mapper.notificationMapper.UserNotificationRepository;
import com.tongxin.smartmall.service.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.CharEncoding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
@Tag(name = "通知 NTF", description = "站内信")
public class NotificationController {

	private final UserNotificationRepository userNotificationRepository;
	private final TokenWhitelistService tokenWhitelistService;

	@GetMapping("/list")
	public HttpResponseEntity<?> list(HttpServletRequest request,
	                                  HttpServletResponse response,
	                                  @RequestParam(defaultValue = "1") int pageNum,
	                                  @RequestParam(defaultValue = "20") int pageSize) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Long userId = userId(request);
		Page<UserNotification> page = userNotificationRepository.findByUserIdOrderByCreateTimeDesc(
				userId, PageRequest.of(Math.max(pageNum - 1, 0), pageSize));
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(page);
	}

	@GetMapping("/unread-count")
	public HttpResponseEntity<?> unreadCount(HttpServletRequest request, HttpServletResponse response) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Long userId = userId(request);
		long count = userNotificationRepository.countByUserIdAndReadFlag(userId, (byte) 0);
		Map<String, Object> body = new HashMap<>();
		body.put("count", count);
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().body(body);
	}

	@PostMapping("/{id}/read")
	@Transactional
	public HttpResponseEntity<?> markRead(HttpServletRequest request,
	                                      HttpServletResponse response,
	                                      @PathVariable Long id) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		Long userId = userId(request);
		userNotificationRepository.findById(id).ifPresent(n -> {
			if (n.getUserId().equals(userId)) {
				n.setReadFlag((byte) 1);
				userNotificationRepository.save(n);
			}
		});
		response.setStatus(HttpResponseStatus.OK.value());
		return HttpResponseEntity.ok().build();
	}

	private Long userId(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		return session.getUserId();
	}
}
