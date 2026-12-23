package com.tongxin.smartmall.service.chat.impl;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.service.chat.OllamaChatClient;
import com.tongxin.smartmall.service.chat.model.ChatSendContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatReplyOrchestrator {

	private final ChatReplyPlanner chatReplyPlanner;
	private final OllamaChatClient ollamaChatClient;

	@Transactional
	public ChatReplyVo send(ChatSendBo bo) {
		ChatSendContext ctx = chatReplyPlanner.prepare(bo);

		String reply;
		if (ctx.getCachedReply() != null) {
			reply = ctx.getCachedReply();
		} else {
			reply = ollamaChatClient.chat(ctx.getSystemPrompt(), ctx.getHistory(), ctx.getUserContent());
			reply = chatReplyPlanner.buildFallbackReply(ctx, reply);
			if (reply == null || reply.isBlank()) {
				reply = "抱歉，我暂时无法回答这个问题。";
			}
			chatReplyPlanner.afterStreamReply(ctx, reply);
		}

		return chatReplyPlanner.finalizeReply(ctx, reply, ctx.getCacheHitType());
	}

	@Transactional
	public void closeChat(Long chatId, Long userId) {
		chatReplyPlanner.closeChat(chatId, userId);
	}
}
