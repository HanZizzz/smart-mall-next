package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.converter.chat.DTOChatSendBoConverter;
import com.tongxin.smartmall.domain.dto.chat.ChatSendDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.chat.ChatService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

	private final ChatService chatService;
	private final TokenWhitelistService tokenWhitelistService;

	@PostMapping("/send")
	public HttpResponseEntity<?> send(HttpServletRequest request,
	                                  HttpServletResponse response,
	                                  @Valid @RequestBody ChatSendDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			Long userId = getUserId(request);
			var bo = DTOChatSendBoConverter.instance.dtoToBo(dto, userId);
			return HttpResponseEntity.ok().body(chatService.sendMessage(bo));
		} catch (BusinessException | IllegalArgumentException e) {
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			log.error("发送客服消息失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("发送失败：" + e.getMessage());
		}
	}

	@GetMapping("/sessions")
	public HttpResponseEntity<?> sessions(HttpServletRequest request, HttpServletResponse response) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			return HttpResponseEntity.ok().body(chatService.listMySessions(getUserId(request)));
		} catch (Exception e) {
			log.error("查询会话列表失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	@GetMapping("/{chatId}/messages")
	public HttpResponseEntity<?> messages(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    @PathVariable Long chatId) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			return HttpResponseEntity.ok().body(chatService.listMessages(chatId, getUserId(request)));
		} catch (IllegalArgumentException e) {
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			log.error("查询消息历史失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	@PostMapping("/{chatId}/close")
	public HttpResponseEntity<?> close(HttpServletRequest request,
	                                   HttpServletResponse response,
	                                   @PathVariable Long chatId) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			chatService.closeSession(chatId, getUserId(request));
			return HttpResponseEntity.ok().body("会话已结束");
		} catch (IllegalArgumentException e) {
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			log.error("关闭会话失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("关闭失败：" + e.getMessage());
		}
	}

	private Long getUserId(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		if (session == null || session.getUserId() == null) {
			throw new BusinessException("未登录或登录已过期");
		}
		return session.getUserId();
	}
}
