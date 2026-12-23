package com.tongxin.smartmall.service.chat.faq;

import com.tongxin.smartmall.config.ChatCacheProperties;
import com.tongxin.smartmall.domain.vo.chat.FaqCacheVo;
import com.tongxin.smartmall.service.chat.cache.ChatQuestionNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * 内存 FAQ 关键词匹配（未命中 Redis 时使用，命中后写入 FAQ 缓存）
 */
@Component
@RequiredArgsConstructor
public class ChatFaqRegistry {

	private final ChatCacheProperties properties;
	private final ChatQuestionNormalizer normalizer;

	public Optional<FaqCacheVo> match(String question) {
		if (question == null || question.isBlank()) {
			return Optional.empty();
		}
		String normalized = normalizer.normalize(question);
		int index = 0;
		for (ChatCacheProperties.FaqItem item : properties.getFaq()) {
			if (item.getAnswer() == null || item.getAnswer().isBlank()) {
				index++;
				continue;
			}
			if (matchesKeywords(normalized, question, item.getKeywords())) {
				return Optional.of(FaqCacheVo.builder()
						.faqCode("faq-" + index)
						.question(item.getQuestion() != null ? item.getQuestion() : question.trim())
						.answer(item.getAnswer())
						.build());
			}
			index++;
		}
		return Optional.empty();
	}

	private boolean matchesKeywords(String normalizedQuestion, String rawQuestion, java.util.List<String> keywords) {
		if (keywords == null || keywords.isEmpty()) {
			return false;
		}
		String rawLower = rawQuestion.toLowerCase(Locale.ROOT);
		for (String keyword : keywords) {
			if (keyword == null || keyword.isBlank()) {
				continue;
			}
			String kwNorm = normalizer.normalize(keyword);
			if (!kwNorm.isEmpty() && normalizedQuestion.contains(kwNorm)) {
				return true;
			}
			if (rawLower.contains(keyword.toLowerCase(Locale.ROOT).trim())) {
				return true;
			}
		}
		return false;
	}
}
