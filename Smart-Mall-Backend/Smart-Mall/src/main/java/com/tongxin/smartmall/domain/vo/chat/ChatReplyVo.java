package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatReplyVo {
	private Long chatId;
	private String reply;
	private ChatCacheHitType cacheHitType;
	@Builder.Default
	private List<ChatRecommendedProductVo> recommendations = new ArrayList<>();
}
