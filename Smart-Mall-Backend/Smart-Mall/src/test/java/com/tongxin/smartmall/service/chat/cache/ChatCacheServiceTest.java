package com.tongxin.smartmall.service.chat.cache;

import com.tongxin.smartmall.config.ChatCacheProperties;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheHitType;
import com.tongxin.smartmall.domain.vo.chat.FaqCacheVo;
import com.tongxin.smartmall.service.chat.faq.ChatFaqRegistry;
import com.tongxin.smartmall.utils.RedisUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatCacheServiceTest {

	@Mock
	private RedisUtil redisUtil;

	private ChatCacheProperties properties;

	private ChatQuestionNormalizer normalizer;
	private ChatFaqRegistry faqRegistry;
	private ChatCacheService chatCacheService;

	@BeforeEach
	void setUp() {
		properties = new ChatCacheProperties();
		properties.getCache().setEnabled(true);
		properties.setFaq(List.of(faqItem("退货", "如何退货", "请在订单页申请退货。")));
		normalizer = new ChatQuestionNormalizer();
		faqRegistry = new ChatFaqRegistry(properties, normalizer);
		chatCacheService = new ChatCacheService(redisUtil, properties, normalizer, faqRegistry);
	}

	@Test
	void lookupBeforeOllama_faqKeywordHit() {
		when(redisUtil.get(eq(RedisUtil.RedisType.CHAT), any(String[].class))).thenReturn(null);

		var result = chatCacheService.lookupBeforeOllama("我想退货怎么办", "sys", false);

		assertEquals(ChatCacheHitType.FAQ, result.getHitType());
		assertEquals("请在订单页申请退货。", result.getReply());
		verify(redisUtil).set(eq(RedisUtil.RedisType.CHAT), any(String[].class), any(FaqCacheVo.class),
				eq(7L), eq(TimeUnit.DAYS));
	}

	@Test
	void lookupBeforeOllama_aiCacheHit() {
		when(redisUtil.get(eq(RedisUtil.RedisType.CHAT), any(String[].class)))
				.thenReturn(null)
				.thenReturn("通用回复");

		var result = chatCacheService.lookupBeforeOllama("商城营业时间", "sys", false);

		assertEquals(ChatCacheHitType.AI, result.getHitType());
		assertEquals("通用回复", result.getReply());
	}

	private static ChatCacheProperties.FaqItem faqItem(String keyword, String question, String answer) {
		ChatCacheProperties.FaqItem item = new ChatCacheProperties.FaqItem();
		item.setKeywords(List.of(keyword));
		item.setQuestion(question);
		item.setAnswer(answer);
		return item;
	}
}
