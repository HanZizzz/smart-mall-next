package com.tongxin.smartmall.service.chat.model;

import com.tongxin.smartmall.domain.entity.Chat;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheHitType;
import com.tongxin.smartmall.domain.vo.chat.ChatRecommendedProductVo;
import com.tongxin.smartmall.domain.vo.chat.ChatSessionMessageVo;
import com.tongxin.smartmall.service.chat.recommend.ChatRecommendIntent;
import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.Optional;

@Value
@Builder
public class ChatSendContext {
	Chat chat;
	Long userId;
	String userContent;
	String systemPrompt;
	List<ChatSessionMessageVo> history;
	List<ChatRecommendedProductVo> recommendations;
	Optional<ChatRecommendIntent> recommendIntent;
	ChatCacheHitType cacheHitType;
	String cachedReply;
	boolean personalized;
	boolean skipGenericCache;
}
