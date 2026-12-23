package com.tongxin.smartmall.service.chat;

import com.tongxin.smartmall.domain.vo.chat.ChatSessionMessageVo;

import java.util.List;
import java.util.function.Consumer;

/**
 * 调用 Ollama / Spring AI 的抽象，便于测试与降级
 */
public interface OllamaChatClient {

	String chat(String systemPrompt, List<ChatSessionMessageVo> history, String userMessage);

	void stream(String systemPrompt, List<ChatSessionMessageVo> history, String userMessage,
				Consumer<String> onChunk);

	boolean isAvailable();
}
