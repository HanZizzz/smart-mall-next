package com.tongxin.smartmall.service.chat.impl;

import com.tongxin.smartmall.domain.bo.chat.ChatSendBo;
import com.tongxin.smartmall.domain.entity.Chat;
import com.tongxin.smartmall.domain.entity.ChatMessage;
import com.tongxin.smartmall.domain.entity.User;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheHitType;
import com.tongxin.smartmall.domain.vo.chat.ChatCacheLookupVo;
import com.tongxin.smartmall.domain.vo.chat.ChatRecommendedProductVo;
import com.tongxin.smartmall.domain.vo.chat.ChatReplyVo;
import com.tongxin.smartmall.domain.vo.chat.ChatSessionMessageVo;
import com.tongxin.smartmall.mapper.authMapper.AuthRepository;
import com.tongxin.smartmall.mapper.chatMapper.ChatMessageRepository;
import com.tongxin.smartmall.mapper.chatMapper.ChatRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.service.chat.cache.ChatCacheService;
import com.tongxin.smartmall.service.chat.model.ChatSendContext;
import com.tongxin.smartmall.service.chat.recommend.ChatProductRecommendService;
import com.tongxin.smartmall.service.chat.recommend.ChatRecommendIntent;
import com.tongxin.smartmall.service.chat.recommend.ChatRecommendIntentDetector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatReplyPlanner {

	private static final int PRODUCT_RECOMMEND_LIMIT = 3;

	private static final String SYSTEM_PROMPT_BASE = """
			你是 Smart-Mall 智慧商城客服助手。仅回答与商城购物相关的问题。
			不知道的内容请建议用户联系人工客服或查看帮助页，不要编造订单号、商品或外链。
			""";

	private final ChatCacheService chatCacheService;
	private final ChatRepository chatRepository;
	private final ChatMessageRepository chatMessageRepository;
	private final AuthRepository authRepository;
	private final ProductRepository productRepository;
	private final ChatRecommendIntentDetector recommendIntentDetector;
	private final ChatProductRecommendService chatProductRecommendService;

	@Transactional
	public ChatSendContext prepare(ChatSendBo bo) {
		if (bo.getContent() == null || bo.getContent().isBlank()) {
			throw new IllegalArgumentException("消息内容不能为空");
		}

		Chat chat = resolveChat(bo);
		String systemPrompt = buildSystemPrompt(bo, chat);

		Optional<ChatRecommendIntent> recommendIntent = recommendIntentDetector.detect(bo.getContent());
		List<ChatRecommendedProductVo> recommendations = new ArrayList<>();
		if (recommendIntent.isPresent()) {
			recommendations = chatProductRecommendService.recommend(
					bo.getUserId(), recommendIntent.get(), PRODUCT_RECOMMEND_LIMIT);
			if (!recommendations.isEmpty()) {
				systemPrompt = systemPrompt + "\n\n" + chatProductRecommendService.buildCatalogPrompt(recommendations);
			} else {
				systemPrompt = systemPrompt + """

						用户正在请求商品推荐，但商城暂无匹配的上架商品。
						请明确告知可前往 Shop 页面浏览，禁止编造品牌、价格或 example.com 等外链。
						""";
			}
		}

		boolean personalized = isPersonalized(bo, chat.getId()) || !recommendations.isEmpty();
		boolean skipGenericCache = recommendIntent.isPresent();

		ChatCacheLookupVo lookup = skipGenericCache
				? ChatCacheLookupVo.builder().hitType(ChatCacheHitType.NONE).build()
				: chatCacheService.lookupBeforeOllama(bo.getContent(), systemPrompt, personalized);

		String cachedReply = null;
		ChatCacheHitType hitType = lookup.getHitType();
		if (hitType != ChatCacheHitType.NONE && lookup.getReply() != null) {
			cachedReply = lookup.getReply();
		}

		List<ChatSessionMessageVo> history = cachedReply == null
				? loadSessionHistory(chat.getId())
				: List.of();

		return ChatSendContext.builder()
				.chat(chat)
				.userId(bo.getUserId())
				.userContent(bo.getContent().trim())
				.systemPrompt(systemPrompt)
				.history(history)
				.recommendations(recommendations)
				.recommendIntent(recommendIntent)
				.cacheHitType(hitType)
				.cachedReply(cachedReply)
				.personalized(personalized)
				.skipGenericCache(skipGenericCache)
				.build();
	}

	@Transactional
	public ChatReplyVo finalizeReply(ChatSendContext ctx, String reply, ChatCacheHitType hitType) {
		Chat chat = ctx.getChat();
		saveUserMessage(chat, ctx.getUserId(), ctx.getUserContent());
		saveAiMessage(chat, reply);
		chat.setUpdateTime(LocalDateTime.now());
		chatRepository.save(chat);

		return ChatReplyVo.builder()
				.chatId(chat.getId())
				.reply(reply)
				.cacheHitType(hitType)
				.recommendations(ctx.getRecommendations())
				.build();
	}

	@Transactional
	public void afterStreamReply(ChatSendContext ctx, String reply) {
		if (ctx.getCachedReply() == null && reply != null && !reply.isBlank()) {
			chatCacheService.afterOllamaReply(
					ctx.getUserContent(), ctx.getSystemPrompt(), reply, ctx.isPersonalized());
		}
	}

	@Transactional
	public void closeChat(Long chatId, Long userId) {
		Chat chat = chatRepository.findById(chatId)
				.orElseThrow(() -> new IllegalArgumentException("会话不存在"));
		if (userId != null && chat.getUser() != null && !userId.equals(chat.getUser().getId())) {
			throw new IllegalArgumentException("无权关闭该会话");
		}
		chat.setStatus((byte) 0);
		chat.setEndedTime(LocalDateTime.now());
		chatRepository.save(chat);
		chatCacheService.clearSession(chatId);
	}

	String buildFallbackReply(ChatSendContext ctx, String reply) {
		if (ctx.getRecommendations().isEmpty()) {
			return reply;
		}
		if (reply == null || reply.isBlank() || reply.contains("暂时不可用")) {
			return chatProductRecommendService.buildFallbackReply(
					ctx.getRecommendIntent().orElse(null), ctx.getRecommendations());
		}
		return reply;
	}

	private String buildSystemPrompt(ChatSendBo bo, Chat chat) {
		StringBuilder sb = new StringBuilder(SYSTEM_PROMPT_BASE.trim());
		resolveProductId(bo, chat).flatMap(productRepository::findById).ifPresent(product -> {
			sb.append("\n当前用户正在咨询的商品：").append(product.getName());
			if (product.getBrand() != null && !product.getBrand().isBlank()) {
				sb.append("（品牌：").append(product.getBrand()).append("）");
			}
			sb.append("。请优先围绕该商品回答，不要编造该商品不存在的规格或价格。");
		});
		return sb.toString();
	}

	private Optional<Long> resolveProductId(ChatSendBo bo, Chat chat) {
		if (bo.getProductId() != null) {
			return Optional.of(bo.getProductId());
		}
		String topic = chat.getTopic();
		if (topic != null && topic.startsWith("product:")) {
			try {
				return Optional.of(Long.parseLong(topic.substring("product:".length())));
			} catch (NumberFormatException ignored) {
				return Optional.empty();
			}
		}
		return Optional.empty();
	}

	private Chat resolveChat(ChatSendBo bo) {
		if (bo.getChatId() != null) {
			Chat existing = chatRepository.findById(bo.getChatId())
					.orElseThrow(() -> new IllegalArgumentException("会话不存在"));
			if (existing.getStatus() != null && existing.getStatus() == 0) {
				throw new IllegalArgumentException("会话已结束，请新建对话");
			}
			return existing;
		}
		Chat chat = new Chat();
		chat.setStatus((byte) 1);
		chat.setStartedTime(LocalDateTime.now());
		chat.setUpdateTime(LocalDateTime.now());
		if (bo.getUserId() != null) {
			User user = authRepository.findById(bo.getUserId()).orElse(null);
			chat.setUser(user);
		}
		if (bo.getProductId() != null) {
			chat.setTopic("product:" + bo.getProductId());
		} else if (bo.getOrderNo() != null && !bo.getOrderNo().isBlank()) {
			chat.setTopic("order:" + bo.getOrderNo().trim());
		}
		return chatRepository.save(chat);
	}

	private boolean isPersonalized(ChatSendBo bo, Long chatId) {
		if (bo.getOrderNo() != null && !bo.getOrderNo().isBlank()) {
			return true;
		}
		if (bo.getProductId() != null) {
			return true;
		}
		if (chatId == null) {
			return false;
		}
		List<ChatSessionMessageVo> cached = chatCacheService.getSessionMessages(chatId);
		if (!cached.isEmpty()) {
			return true;
		}
		return !chatMessageRepository.findTop20ByChat_IdOrderByCreateTimeAsc(chatId).isEmpty();
	}

	private List<ChatSessionMessageVo> loadSessionHistory(Long chatId) {
		List<ChatSessionMessageVo> cached = chatCacheService.getSessionMessages(chatId);
		if (!cached.isEmpty()) {
			return cached;
		}
		List<ChatMessage> fromDb = chatMessageRepository.findTop20ByChat_IdOrderByCreateTimeAsc(chatId);
		List<ChatSessionMessageVo> list = fromDb.stream()
				.map(m -> ChatSessionMessageVo.builder()
						.senderType(m.getSenderType())
						.content(m.getContent())
						.createTime(m.getCreateTime())
						.build())
				.collect(Collectors.toList());
		if (!list.isEmpty()) {
			chatCacheService.replaceSessionMessages(chatId, list);
		}
		return list;
	}

	private void saveUserMessage(Chat chat, Long userId, String content) {
		ChatMessage msg = new ChatMessage();
		msg.setChat(chat);
		msg.setSenderType((byte) 0);
		msg.setSenderId(userId);
		msg.setMsgType((byte) 0);
		msg.setContent(content);
		msg.setCreateTime(LocalDateTime.now());
		chatMessageRepository.save(msg);
		chatCacheService.appendSessionMessage(chat.getId(), ChatSessionMessageVo.builder()
				.senderType((byte) 0)
				.content(content)
				.createTime(msg.getCreateTime())
				.build());
	}

	private void saveAiMessage(Chat chat, String content) {
		ChatMessage msg = new ChatMessage();
		msg.setChat(chat);
		msg.setSenderType((byte) 1);
		msg.setSenderId(0L);
		msg.setMsgType((byte) 0);
		msg.setContent(content);
		msg.setCreateTime(LocalDateTime.now());
		chatMessageRepository.save(msg);
		chatCacheService.appendSessionMessage(chat.getId(), ChatSessionMessageVo.builder()
				.senderType((byte) 1)
				.content(content)
				.createTime(msg.getCreateTime())
				.build());
	}
}
