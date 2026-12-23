package com.tongxin.smartmall.service.chat.recommend;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/**
 * 客服导购意图：规则搜索 + 推荐过滤共用
 */
@Value
@Builder
public class ChatRecommendIntent {
	String topicLabel;
	List<String> searchKeywords;
	List<String> categoryNames;
}
