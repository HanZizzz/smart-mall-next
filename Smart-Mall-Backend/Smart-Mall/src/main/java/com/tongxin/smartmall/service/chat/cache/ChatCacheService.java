package com.tongxin.smartmall.service.chat.cache;

import com.tongxin.smartmall.config.ChatCacheProperties;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheHitType;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheLookupVo;
import com.tongxin.smartmall.domain.vo.chat.ChatSessionMessageVo;
import com.tongxin.smartmall.domain.vo.chat.FaqCacheVo;
import com.tongxin.smartmall.service.chat.faq.ChatFaqRegistry;
import com.tongxin.smartmall.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * AI 客服 Redis 三层缓存
 * <ol>
 *   <li>FAQ：chat:faq:{md5(normalize(question))}</li>
 *   <li>AI 通用回复：chat:ai:{model}:{promptVer}:{md5(systemPrompt+question)}</li>
 *   <li>会话热数据：chat:session:{chatId}:messages（List）</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatCacheService {

	private static final String PREFIX_FAQ = "chat";
	private static final String PREFIX_AI = "chat";
	private static final String PREFIX_SESSION = "chat";

	private final RedisUtil redisUtil;
	private final ChatCacheProperties properties;
	private final ChatQuestionNormalizer normalizer;
	private final ChatFaqRegistry faqRegistry;

	/**
	 * ① FAQ 缓存 + 内存关键词 → 命中则跳过 Ollama
	 */
	public ChatCacheLookupVo lookupBeforeOllama(String question, String systemPrompt, boolean personalized) {
		if (!properties.getCache().isEnabled()) {
			return ChatCacheLookupVo.builder().hitType(ChatCacheHitType.NONE).build();
		}

		Optional<FaqCacheVo> faq = getFaq(question);
		if (faq.isPresent()) {
			return ChatCacheLookupVo.builder()
					.hitType(ChatCacheHitType.FAQ)
					.reply(faq.get().getAnswer())
					.faq(faq.get())
					.build();
		}

		if (!personalized) {
			Optional<String> aiCached = getAiReply(systemPrompt, question);
			if (aiCached.isPresent()) {
				return ChatCacheLookupVo.builder()
						.hitType(ChatCacheHitType.AI)
						.reply(aiCached.get())
						.build();
			}
		}

		return ChatCacheLookupVo.builder().hitType(ChatCacheHitType.NONE).build();
	}

	public Optional<FaqCacheVo> getFaq(String question) {
		if (question == null || question.isBlank()) {
			return Optional.empty();
		}
		if (!properties.getCache().isEnabled()) {
			return faqRegistry.match(question);
		}

		String hash = normalizer.faqCacheHash(question);
		String[] keys = {PREFIX_FAQ, "faq", hash};
		Object cached = redisUtil.get(RedisUtil.RedisType.CHAT, keys);
		if (cached instanceof FaqCacheVo vo) {
			return Optional.of(vo);
		}

		Optional<FaqCacheVo> matched = faqRegistry.match(question);
		matched.ifPresent(vo -> putFaq(question, vo));
		return matched;
	}

	public void putFaq(String question, FaqCacheVo faq) {
		if (!properties.getCache().isEnabled() || question == null || faq == null) {
			return;
		}
		String hash = normalizer.faqCacheHash(question);
		String[] keys = {PREFIX_FAQ, "faq", hash};
		long ttlDays = properties.getCache().getFaqTtlDays();
		redisUtil.set(RedisUtil.RedisType.CHAT, keys, faq, ttlDays, TimeUnit.DAYS);
	}

	public long invalidateAllFaq() {
		return redisUtil.deletePattern(RedisUtil.RedisType.CHAT, "chat:faq:*");
	}

	/**
	 * ② AI 通用问答缓存（无个性化、无会话历史时）
	 */
	public Optional<String> getAiReply(String systemPrompt, String question) {
		if (!properties.getCache().isEnabled() || question == null || question.isBlank()) {
			return Optional.empty();
		}
		String[] keys = aiKeyParts(systemPrompt, question);
		Object cached = redisUtil.get(RedisUtil.RedisType.CHAT, keys);
		if (cached instanceof String s) {
			return Optional.of(s);
		}
		return Optional.empty();
	}

	public void putAiReply(String systemPrompt, String question, String reply) {
		if (!properties.getCache().isEnabled() || reply == null || reply.isBlank() || question == null) {
			return;
		}
		String[] keys = aiKeyParts(systemPrompt, question);
		long ttlHours = properties.getCache().getAiTtlHours();
		redisUtil.set(RedisUtil.RedisType.CHAT, keys, reply, ttlHours, TimeUnit.HOURS);
	}

	public long invalidateAllAi() {
		return redisUtil.deletePattern(RedisUtil.RedisType.CHAT, "chat:ai:*");
	}

	/**
	 * Ollama 返回后回填 ①②
	 */
	public void afterOllamaReply(String question, String systemPrompt, String reply, boolean personalized) {
		if (reply == null || reply.isBlank()) {
			return;
		}
		if (!personalized) {
			putAiReply(systemPrompt, question, reply);
		}
	}

	/**
	 * ③ 会话热数据 List
	 */
	@SuppressWarnings("unchecked")
	public List<ChatSessionMessageVo> getSessionMessages(Long chatId) {
		if (chatId == null || !properties.getCache().isEnabled()) {
			return Collections.emptyList();
		}
		String[] keys = sessionKeyParts(chatId);
		List<Object> raw = redisUtil.lRange(RedisUtil.RedisType.CHAT, keys, 0, -1);
		if (raw == null || raw.isEmpty()) {
			return Collections.emptyList();
		}
		List<ChatSessionMessageVo> result = new ArrayList<>(raw.size());
		for (Object item : raw) {
			if (item instanceof ChatSessionMessageVo vo) {
				result.add(vo);
			}
		}
		return result;
	}

	public void appendSessionMessage(Long chatId, ChatSessionMessageVo message) {
		if (chatId == null || message == null || !properties.getCache().isEnabled()) {
			return;
		}
		String[] keys = sessionKeyParts(chatId);
		redisUtil.lRightPush(RedisUtil.RedisType.CHAT, keys, message);
		trimSessionList(keys);
		long ttlMinutes = properties.getCache().getSessionTtlMinutes();
		redisUtil.expire(RedisUtil.RedisType.CHAT, keys, ttlMinutes, TimeUnit.MINUTES);
	}

	public void replaceSessionMessages(Long chatId, List<ChatSessionMessageVo> messages) {
		if (chatId == null || !properties.getCache().isEnabled()) {
			return;
		}
		clearSession(chatId);
		if (messages == null || messages.isEmpty()) {
			return;
		}
		String[] keys = sessionKeyParts(chatId);
		redisUtil.lRightPushAll(RedisUtil.RedisType.CHAT, keys, new ArrayList<>(messages));
		trimSessionList(keys);
		long ttlMinutes = properties.getCache().getSessionTtlMinutes();
		redisUtil.expire(RedisUtil.RedisType.CHAT, keys, ttlMinutes, TimeUnit.MINUTES);
	}

	public void clearSession(Long chatId) {
		if (chatId == null) {
			return;
		}
		redisUtil.delete(RedisUtil.RedisType.CHAT, sessionKeyParts(chatId));
	}

	private void trimSessionList(String[] keys) {
		int max = properties.getCache().getSessionMaxMessages();
		Long size = redisUtil.lSize(RedisUtil.RedisType.CHAT, keys);
		if (size != null && size > max) {
			long start = size - max;
			List<Object> tail = redisUtil.lRange(RedisUtil.RedisType.CHAT, keys, start, -1);
			redisUtil.delete(RedisUtil.RedisType.CHAT, keys);
			if (tail != null && !tail.isEmpty()) {
				redisUtil.lRightPushAll(RedisUtil.RedisType.CHAT, keys, tail);
			}
		}
	}

	private String[] aiKeyParts(String systemPrompt, String question) {
		ChatCacheProperties.Cache cache = properties.getCache();
		String hash = normalizer.aiCacheHash(systemPrompt, question);
		return new String[]{PREFIX_AI, "ai", cache.getModel(), cache.getPromptVersion(), hash};
	}

	private String[] sessionKeyParts(Long chatId) {
		return new String[]{PREFIX_SESSION, "session", String.valueOf(chatId), "messages"};
	}
}
