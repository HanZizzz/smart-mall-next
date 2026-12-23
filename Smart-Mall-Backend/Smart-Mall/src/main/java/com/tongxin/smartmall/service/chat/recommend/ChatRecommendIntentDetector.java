package com.tongxin.smartmall.service.chat.recommend;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 识别「推荐/选购 + 品类或商品词」类导购意图
 */
@Component
public class ChatRecommendIntentDetector {

	private static final Pattern RECOMMEND_TRIGGER = Pattern.compile(
			"推荐|介绍|有什么|有哪些|帮我找|帮我选|帮我挑|想买|想要|来几个|哪个好|给我|看看|逛逛|suggest|recommend",
			Pattern.CASE_INSENSITIVE
	);

	private static final Map<String, TopicRule> TOPIC_RULES = Map.of(
			"外套", new TopicRule(
					List.of("外套", "夹克", "大衣", "风衣", "jacket", "coat", "outerwear"),
					List.of("服饰", "服装", "Clothing")
			),
			"服饰", new TopicRule(
					List.of("衣服", "穿搭", "服饰", "clothing", "apparel"),
					List.of("服饰", "服装", "Clothing")
			),
			"电子", new TopicRule(
					List.of("手机", "电脑", "耳机", "数码", "电子", "phone", "laptop"),
					List.of("电子产品", "数码", "Electronic")
			),
			"家居", new TopicRule(
					List.of("家居", "床品", "收纳", "home"),
					List.of("家居", "Home")
			)
	);

	public Optional<ChatRecommendIntent> detect(String question) {
		if (question == null || question.isBlank()) {
			return Optional.empty();
		}
		String raw = question.trim();
		String lower = raw.toLowerCase(Locale.ROOT);
		boolean recommendTrigger = RECOMMEND_TRIGGER.matcher(raw).find();

		TopicRule matchedRule = null;
		String topicLabel = null;
		for (Map.Entry<String, TopicRule> entry : TOPIC_RULES.entrySet()) {
			if (containsAny(lower, raw, entry.getValue().keywords())) {
				matchedRule = entry.getValue();
				topicLabel = entry.getKey();
				break;
			}
		}

		if (!recommendTrigger && matchedRule == null) {
			return Optional.empty();
		}
		if (!recommendTrigger) {
			// 仅品类词且带选购语气时视为导购
			if (!raw.matches(".*[吗呢么？?].*") && !containsAny(lower, raw, List.of("买", "选", "要"))) {
				return Optional.empty();
			}
		}

		LinkedHashSet<String> keywords = new LinkedHashSet<>();
		LinkedHashSet<String> categories = new LinkedHashSet<>();
		if (matchedRule != null) {
			keywords.addAll(matchedRule.keywords());
			categories.addAll(matchedRule.categoryNames());
			if (topicLabel != null) {
				keywords.add(topicLabel);
			}
		} else {
			keywords.add(extractLooseKeyword(raw));
			categories.add("服饰");
		}

		return Optional.of(ChatRecommendIntent.builder()
				.topicLabel(topicLabel != null ? topicLabel : "商品")
				.searchKeywords(new ArrayList<>(keywords))
				.categoryNames(new ArrayList<>(categories))
				.build());
	}

	private static boolean containsAny(String lower, String raw, List<String> terms) {
		for (String term : terms) {
			if (term == null || term.isBlank()) {
				continue;
			}
			if (lower.contains(term.toLowerCase(Locale.ROOT)) || raw.contains(term)) {
				return true;
			}
		}
		return false;
	}

	private static String extractLooseKeyword(String raw) {
		String cleaned = raw.replaceAll("[\\s，。！？?!,.]", "");
		for (String trigger : List.of("推荐", "介绍", "有什么", "帮我找", "帮我选", "想买", "想要")) {
			cleaned = cleaned.replace(trigger, "");
		}
		return cleaned.isBlank() ? "商品" : cleaned;
	}

	private record TopicRule(List<String> keywords, List<String> categoryNames) {
	}
}
