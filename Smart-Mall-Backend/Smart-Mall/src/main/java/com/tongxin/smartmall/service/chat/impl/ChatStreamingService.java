package com.tongxin.smartmall.service.chat.impl;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheHitType;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.service.chat.ChatStreamEmitter;
import com.tongxin.smartmall.service.chat.OllamaChatClient;
import com.tongxin.smartmall.service.chat.model.ChatSendContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ChatStreamingService {

	private final ChatReplyPlanner chatReplyPlanner;
	private final OllamaChatClient ollamaChatClient;
	private final TaskExecutor chatStreamExecutor;

	public ChatStreamingService(
			ChatReplyPlanner chatReplyPlanner,
			OllamaChatClient ollamaChatClient,
			@Qualifier("chatStreamExecutor") TaskExecutor chatStreamExecutor) {
		this.chatReplyPlanner = chatReplyPlanner;
		this.ollamaChatClient = ollamaChatClient;
		this.chatStreamExecutor = chatStreamExecutor;
	}

	public void sendStreaming(ChatSendBo bo, ChatStreamEmitter emitter) {
		chatStreamExecutor.execute(() -> doSendStreaming(bo, emitter));
	}

	private void doSendStreaming(ChatSendBo bo, ChatStreamEmitter emitter) {
		try {
			ChatSendContext ctx = chatReplyPlanner.prepare(bo);

			if (ctx.getCachedReply() != null) {
				emitter.onDelta(ctx.getCachedReply());
				ChatReplyVo vo = chatReplyPlanner.finalizeReply(ctx, ctx.getCachedReply(), ctx.getCacheHitType());
				emitter.onDone(vo);
				return;
			}

			StringBuilder fullReply = new StringBuilder();
			ollamaChatClient.stream(
					ctx.getSystemPrompt(),
					ctx.getHistory(),
					ctx.getUserContent(),
					chunk -> {
						fullReply.append(chunk);
						emitter.onDelta(chunk);
					}
			);

			String reply = chatReplyPlanner.buildFallbackReply(ctx, fullReply.toString().trim());
			if (reply.isBlank()) {
				reply = "抱歉，我暂时无法回答这个问题。";
			}

			chatReplyPlanner.afterStreamReply(ctx, reply);
			ChatReplyVo vo = chatReplyPlanner.finalizeReply(ctx, reply, ChatCacheHitType.NONE);
			emitter.onDone(vo);
		} catch (IllegalArgumentException e) {
			emitter.onError(e.getMessage());
		} catch (Exception e) {
			log.error("WebSocket 流式客服失败", e);
			emitter.onError("发送失败，请稍后重试");
		}
	}
}
