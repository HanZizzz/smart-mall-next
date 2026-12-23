package com.tongxin.smartmall.service.chat.impl;

import com.tongxin.smartmall.domain.vo.chat.ChatSessionMessageVo;
import com.tongxin.smartmall.service.chat.OllamaChatClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class OllamaChatClientImpl implements OllamaChatClient {

	private final ObjectProvider<ChatModel> chatModelProvider;

	@Override
	public String chat(String systemPrompt, List<ChatSessionMessageVo> history, String userMessage) {
		ChatModel chatModel = chatModelProvider.getIfAvailable();
		if (chatModel == null) {
			log.warn("ChatModel 未就绪，返回降级回复");
			return offlineMessage();
		}
		try {
			Prompt prompt = buildPrompt(systemPrompt, history, userMessage);
			var response = chatModel.call(prompt);
			String text = response.getResult().getOutput().getText();
			return text != null && !text.isBlank() ? text : "抱歉，我暂时无法回答这个问题。";
		} catch (Exception e) {
			log.error("Ollama 调用失败", e);
			return offlineMessage();
		}
	}

	@Override
	public void stream(String systemPrompt, List<ChatSessionMessageVo> history, String userMessage,
					   Consumer<String> onChunk) {
		ChatModel chatModel = chatModelProvider.getIfAvailable();
		if (chatModel == null) {
			log.warn("ChatModel 未就绪，返回降级回复");
			onChunk.accept(offlineMessage());
			return;
		}
		try {
			Prompt prompt = buildPrompt(systemPrompt, history, userMessage);
			chatModel.stream(prompt)
					.mapNotNull(response -> {
						if (response.getResult() == null || response.getResult().getOutput() == null) {
							return null;
						}
						String text = response.getResult().getOutput().getText();
						return (text == null || text.isBlank()) ? null : text;
					})
					.doOnNext(onChunk::accept)
					.blockLast();
		} catch (Exception e) {
			log.error("Ollama 流式调用失败", e);
			onChunk.accept(offlineMessage());
		}
	}

	@Override
	public boolean isAvailable() {
		return chatModelProvider.getIfAvailable() != null;
	}

	private static Prompt buildPrompt(String systemPrompt, List<ChatSessionMessageVo> history, String userMessage) {
		List<Message> messages = new ArrayList<>();
		if (systemPrompt != null && !systemPrompt.isBlank()) {
			messages.add(new SystemMessage(systemPrompt));
		}
		if (history != null) {
			for (ChatSessionMessageVo item : history) {
				if (item.getContent() == null || item.getContent().isBlank()) {
					continue;
				}
				if (item.getSenderType() != null && item.getSenderType() == 0) {
					messages.add(new UserMessage(item.getContent()));
				} else {
					messages.add(new AssistantMessage(item.getContent()));
				}
			}
		}
		messages.add(new UserMessage(userMessage));
		return new Prompt(messages);
	}

	private static String offlineMessage() {
		return "客服助手暂时不可用，请稍后再试或通过「联系我们」留言。";
	}
}
