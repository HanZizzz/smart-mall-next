package com.tongxin.smartmall.service.chat.impl;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.entity.Chat;
import com.tongxin.smartmall.domain.entity.ChatMessage;
import com.tongxin.smartmall.domain.vo.chat.ChatMessageItemVo;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.domain.vo.chat.ChatSessionVo;
import com.tongxin.smartmall.mapper.chatMapper.ChatMessageRepository;
import com.tongxin.smartmall.mapper.chatMapper.ChatRepository;
import com.tongxin.smartmall.service.chat.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

	private final ChatReplyOrchestrator chatReplyOrchestrator;
	private final ChatRepository chatRepository;
	private final ChatMessageRepository chatMessageRepository;

	@Override
	public ChatReplyVo sendMessage(ChatSendBo bo) {
		if (bo.getChatId() != null) {
			requireActiveChat(bo.getChatId(), bo.getUserId());
		}
		return chatReplyOrchestrator.send(bo);
	}

	@Override
	public List<ChatSessionVo> listMySessions(Long userId) {
		return chatRepository.findByUser_IdOrderByUpdateTimeDesc(userId).stream()
				.map(this::toSessionVo)
				.toList();
	}

	@Override
	public List<ChatMessageItemVo> listMessages(Long chatId, Long userId) {
		assertChatOwner(chatId, userId);
		return chatMessageRepository.findByChat_IdOrderByCreateTimeAsc(chatId).stream()
				.map(this::toMessageVo)
				.toList();
	}

	@Override
	public void closeSession(Long chatId, Long userId) {
		assertChatOwner(chatId, userId);
		chatReplyOrchestrator.closeChat(chatId, userId);
	}

	private void assertChatOwner(Long chatId, Long userId) {
		chatRepository.findByIdAndUser_Id(chatId, userId)
				.orElseThrow(() -> new IllegalArgumentException("会话不存在或无权访问"));
	}

	private Chat requireActiveChat(Long chatId, Long userId) {
		Chat chat = chatRepository.findByIdAndUser_Id(chatId, userId)
				.orElseThrow(() -> new IllegalArgumentException("会话不存在或无权访问"));
		if (chat.getStatus() != null && chat.getStatus() == 0) {
			throw new IllegalArgumentException("会话已结束，请新建对话");
		}
		return chat;
	}

	private ChatSessionVo toSessionVo(Chat chat) {
		return ChatSessionVo.builder()
				.id(chat.getId())
				.topic(chat.getTopic())
				.status(chat.getStatus())
				.startedTime(chat.getStartedTime())
				.updateTime(chat.getUpdateTime())
				.build();
	}

	private ChatMessageItemVo toMessageVo(ChatMessage message) {
		return ChatMessageItemVo.builder()
				.id(message.getId())
				.senderType(message.getSenderType())
				.content(message.getContent())
				.createTime(message.getCreateTime())
				.build();
	}
}
