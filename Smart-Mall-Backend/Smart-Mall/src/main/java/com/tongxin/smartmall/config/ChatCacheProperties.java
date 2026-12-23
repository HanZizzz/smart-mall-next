package com.tongxin.smartmall.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * AI 客服 Redis 三层缓存配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "smart-mall.chat")
public class ChatCacheProperties {

	private Cache cache = new Cache();
	private List<FaqItem> faq = new ArrayList<>();

	@Data
	public static class Cache {
		private boolean enabled = true;
		private int faqTtlDays = 7;
		private int aiTtlHours = 6;
		private int sessionTtlMinutes = 30;
		private int sessionMaxMessages = 20;
		/** 变更 System Prompt 时递增，避免 AI 缓存污染 */
		private String promptVersion = "v2";
		private String model = "qwen2.5:3b";
	}

	@Data
	public static class FaqItem {
		private List<String> keywords = new ArrayList<>();
		private String question;
		private String answer;
	}
}
