package com.tongxin.smartmall.service.chat.cache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ChatQuestionNormalizerTest {

	private final ChatQuestionNormalizer normalizer = new ChatQuestionNormalizer();

	@Test
	void normalize_stripsPunctuationAndCase() {
		assertEquals("怎么退货", normalizer.normalize("  怎么退货？  "));
		assertEquals("怎么退货", normalizer.normalize("怎么退货!!!"));
	}

	@Test
	void faqCacheHash_sameAfterNormalize() {
		String a = normalizer.faqCacheHash("怎么退货？");
		String b = normalizer.faqCacheHash("怎么  退货");
		assertEquals(a, b);
	}

	@Test
	void faqCacheHash_diffForDifferentQuestions() {
		assertNotEquals(
				normalizer.faqCacheHash("怎么退货"),
				normalizer.faqCacheHash("运费多少"));
	}
}
