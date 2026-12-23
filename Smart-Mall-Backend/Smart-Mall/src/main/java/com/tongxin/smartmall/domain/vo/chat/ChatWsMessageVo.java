package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * WebSocket 客服消息帧（JSON）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatWsMessageVo {
	private String type;
	private Long chatId;
	private String content;
	private String reply;
	private String cacheHitType;
	@Builder.Default
	private List<ChatRecommendedProductVo> recommendations = new ArrayList<>();
	private Integer count;
	private String message;
	private Long productId;
	private String orderNo;
}
