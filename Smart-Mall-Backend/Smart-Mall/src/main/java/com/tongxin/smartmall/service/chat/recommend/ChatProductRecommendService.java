package com.tongxin.smartmall.service.chat.recommend;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.chat.ChatRecommendedProductVo;
import com.tongxin.smartmall.domain.vo.recommend.PersonalizedRecommendResultVo;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.service.RecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 客服导购：规则搜索（名称/分类） + 个性化推荐，合并去重取 TopN
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatProductRecommendService {

	private static final byte STATUS_ON_SHELF = 1;
	private static final int RULE_FETCH_SIZE = 10;
	private static final int RECOMMEND_POOL_SIZE = 30;

	private final ProductMapper productMapper;
	private final ProductRepository productRepository;
	private final RecommendService recommendService;

	public List<ChatRecommendedProductVo> recommend(Long userId, ChatRecommendIntent intent, int limit) {
		if (intent == null || limit < 1) {
			return List.of();
		}

		Map<Long, Product> merged = new LinkedHashMap<>();

		for (Product product : searchByRules(intent)) {
			putIfAbsent(merged, product);
			if (merged.size() >= limit) {
				break;
			}
		}

		if (merged.size() < limit && userId != null) {
			for (Long productId : loadPersonalizedIds(userId)) {
				if (merged.size() >= limit) {
					break;
				}
				productRepository.findById(productId).ifPresent(product -> {
					if (isOnShelf(product) && matchesIntent(product, intent)) {
						putIfAbsent(merged, product);
					}
				});
			}
		}

		if (merged.size() < limit) {
			for (Long hotId : recommendService.getHotProducts(RECOMMEND_POOL_SIZE)) {
				if (merged.size() >= limit) {
					break;
				}
				productRepository.findById(hotId).ifPresent(product -> {
					if (isOnShelf(product) && matchesIntent(product, intent)) {
						putIfAbsent(merged, product);
					}
				});
			}
		}

		return merged.values().stream()
				.limit(limit)
				.map(this::toVo)
				.toList();
	}

	private List<Product> searchByRules(ChatRecommendIntent intent) {
		Set<Long> seen = new LinkedHashSet<>();
		List<Product> results = new ArrayList<>();

		for (String keyword : intent.getSearchKeywords()) {
			appendRuleResults(results, seen, queryByName(keyword));
			if (results.size() >= RULE_FETCH_SIZE) {
				return results;
			}
		}

		for (String categoryName : intent.getCategoryNames()) {
			appendRuleResults(results, seen, queryByCategory(categoryName, null));
			if (results.size() >= RULE_FETCH_SIZE) {
				return results;
			}
		}

		for (String keyword : intent.getSearchKeywords()) {
			for (String categoryName : intent.getCategoryNames()) {
				appendRuleResults(results, seen, queryByCategory(categoryName, keyword));
				if (results.size() >= RULE_FETCH_SIZE) {
					return results;
				}
			}
		}

		return results;
	}

	private List<Product> queryByName(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return List.of();
		}
		Page<Product> page = new Page<>(1, RULE_FETCH_SIZE);
		return productMapper.selectProductPageWithCondition(
				page, keyword, null, null, null, null, null, null
		).getRecords();
	}

	private List<Product> queryByCategory(String categoryName, String nameKeyword) {
		if (categoryName == null || categoryName.isBlank()) {
			return List.of();
		}
		Page<Product> page = new Page<>(1, RULE_FETCH_SIZE);
		return productMapper.selectProductPageByCategoryName(
				page, categoryName, nameKeyword, null, null, null, null, null
		).getRecords();
	}

	private List<Long> loadPersonalizedIds(Long userId) {
		try {
			PersonalizedRecommendResultVo result = recommendService.recommendPersonalized(userId, RECOMMEND_POOL_SIZE);
			if (result.getProductIds() != null) {
				return result.getProductIds();
			}
		} catch (Exception e) {
			log.warn("客服导购调用个性化推荐失败 userId={}: {}", userId, e.getMessage());
		}
		return List.of();
	}

	private static void appendRuleResults(List<Product> target, Set<Long> seen, List<Product> batch) {
		for (Product product : batch) {
			if (product == null || product.getId() == null || !seen.add(product.getId())) {
				continue;
			}
			if (!isOnShelf(product)) {
				continue;
			}
			target.add(product);
		}
	}

	private static void putIfAbsent(Map<Long, Product> merged, Product product) {
		if (product == null || product.getId() == null || !isOnShelf(product)) {
			return;
		}
		merged.putIfAbsent(product.getId(), product);
	}

	static boolean matchesIntent(Product product, ChatRecommendIntent intent) {
		String name = safe(product.getName());
		String desc = safe(product.getDescription());
		String brand = safe(product.getBrand());
		String category = product.getCategory() != null ? safe(product.getCategory().getName()) : "";
		String blob = (name + " " + desc + " " + brand + " " + category).toLowerCase(Locale.ROOT);

		for (String keyword : intent.getSearchKeywords()) {
			if (keyword != null && !keyword.isBlank()
					&& blob.contains(keyword.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		for (String categoryName : intent.getCategoryNames()) {
			if (categoryName != null && !categoryName.isBlank()
					&& category.toLowerCase(Locale.ROOT).contains(categoryName.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		return false;
	}

	private static boolean isOnShelf(Product product) {
		return product.getStatus() != null && product.getStatus() == STATUS_ON_SHELF;
	}

	private static String safe(String value) {
		return value == null ? "" : value;
	}

	private ChatRecommendedProductVo toVo(Product product) {
		return ChatRecommendedProductVo.builder()
				.productId(product.getId())
				.name(product.getName())
				.price(product.getPrice())
				.mainImage(product.getMainImage())
				.productPath("/product/" + product.getId())
				.build();
	}

	public String buildCatalogPrompt(List<ChatRecommendedProductVo> products) {
		if (products == null || products.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder("""
				以下是商城当前可售的真实商品（只能推荐这些，禁止编造其他商品名、价格或链接）：
				""");
		int index = 1;
		for (ChatRecommendedProductVo item : products) {
			sb.append(index++).append(". ")
					.append("名称=").append(item.getName())
					.append("，价格=").append(item.getPrice() != null ? item.getPrice() : "面议")
					.append("，链接=").append(item.getProductPath())
					.append('\n');
		}
		sb.append("请用 2-4 句话简要说明推荐理由，并引导用户点击链接查看详情。");
		sb.append("链接请使用 Markdown 格式：[商品名称](/product/商品ID)，例如 [").append(products.get(0).getName()).append("](").append(products.get(0).getProductPath()).append(")，不要只罗列裸路径。");
		return sb.toString();
	}

	public String buildFallbackReply(ChatRecommendIntent intent, List<ChatRecommendedProductVo> products) {
		String topic = intent != null && intent.getTopicLabel() != null ? intent.getTopicLabel() : "商品";
		StringBuilder sb = new StringBuilder("为您挑选了以下").append(topic).append("，点击查看详情：\n");
		int index = 1;
		for (ChatRecommendedProductVo item : products) {
			sb.append(index++).append(". ").append(item.getName());
			if (item.getPrice() != null) {
				sb.append("（¥").append(item.getPrice()).append("）");
			}
			sb.append(" → ").append(item.getProductPath()).append('\n');
		}
		return sb.toString().trim();
	}
}
