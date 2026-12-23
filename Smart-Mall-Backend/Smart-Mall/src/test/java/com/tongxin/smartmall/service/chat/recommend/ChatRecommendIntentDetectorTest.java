package com.tongxin.smartmall.service.chat.recommend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChatRecommendIntentDetectorTest {

	private final ChatRecommendIntentDetector detector = new ChatRecommendIntentDetector();

	@Test
	void detectsRecommendCoatIntent() {
		var intent = detector.detect("帮我推荐几件外套");
		assertTrue(intent.isPresent());
		assertEquals("外套", intent.get().getTopicLabel());
		assertTrue(intent.get().getSearchKeywords().contains("外套"));
	}

	@Test
	void detectsRecommendKeywordOnlyWithQuestionTone() {
		var intent = detector.detect("有什么外套吗");
		assertTrue(intent.isPresent());
	}

	@Test
	void ignoresGenericPolicyQuestion() {
		assertTrue(detector.detect("怎么退货").isEmpty());
		assertTrue(detector.detect("你好").isEmpty());
	}
}
