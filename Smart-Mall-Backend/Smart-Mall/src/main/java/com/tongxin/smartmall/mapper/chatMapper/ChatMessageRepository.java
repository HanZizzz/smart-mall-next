package com.tongxin.smartmall.mapper.chatMapper;

import com.tongxin.smartmall.domain.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

	List<ChatMessage> findTop20ByChat_IdOrderByCreateTimeAsc(Long chatId);

	List<ChatMessage> findByChat_IdOrderByCreateTimeAsc(Long chatId);
}
