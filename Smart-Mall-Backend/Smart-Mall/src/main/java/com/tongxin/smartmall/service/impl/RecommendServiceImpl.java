package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.model.UserBehavior;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.productMapper.ProductTagMapper;
import com.tongxin.smartmall.mapper.recommend.UserProfileMapper;
import com.tongxin.smartmall.mapper.recommend.UserSimilarityMapper;
import com.tongxin.smartmall.mapper.recommend.ItemSimilarityMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tongxin.smartmall.config.RecommendCacheProperties;
import com.tongxin.smartmall.domain.vo.recommend.PersonalizedRecommendResultVo;
import com.tongxin.smartmall.domain.vo.recommend.RecommendCacheEntryVo;
import com.tongxin.smartmall.service.recommend.ab.RecommendAbExperimentService;
import com.tongxin.smartmall.service.recommend.cache.RecommendCacheService;
import com.tongxin.smartmall.service.recommend.embedding.ProductEmbeddingRecallService;
import com.tongxin.smartmall.service.recommend.eval.RecommendExposureService;
import com.tongxin.smartmall.service.recommend.mf.RecommendMfService;
import com.tongxin.smartmall.service.RecommendService;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.utils.SimilarityCalcUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: RecommendServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/2/12 15:54
 * @Description: 推荐服务实现类
 */
@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

	@Resource
	private UserSimilarityMapper userSimilarityMapper;
	@Resource
	private ItemSimilarityMapper itemSimilarityMapper;
	@Resource
	private UserProfileMapper userProfileMapper;
	@Resource
	private ProductTagMapper productTagMapper;
	@Resource
	private ProductMapper productMapper;


	// 注入用户行为服务（查询用户浏览/购买等行为）
	@Autowired
	private UserBehaviorService userBehaviorService;

	// 相似度计算工具类（余弦/皮尔逊）
	@Resource
	private SimilarityCalcUtil similarityCalculator;

	@Resource
	private RecommendCacheService recommendCacheService;

	@Resource
	private RecommendCacheProperties recommendCacheProperties;

	@Resource
	private RecommendMfService recommendMfService;

	@Resource
	private ProductEmbeddingRecallService productEmbeddingRecallService;

	@Resource
	private RecommendAbExperimentService abExperimentService;

	@Resource
	private RecommendExposureService exposureService;

	private static final int COLD_START_MIN_INTERACTIONS = 2;

	// ====================== UserCF 相关 ======================
	@Override
	public Map<Long, Map<Long, Double>> buildUserProductScoreMatrix() {
		// 查询所有有效行为（已清洗：去重、过滤异常数据）
		List<UserBehavior> behaviors = userBehaviorService.listValidBehaviors();
		if (CollectionUtils.isEmpty(behaviors)) {
			return new HashMap<>();
		}

		// 按用户分组，计算每个用户对每个商品的总分（累加不同行为的权重）
		Map<Long, Map<Long, Integer>> userProductTotalScore = new HashMap<>();
		for (UserBehavior behavior : behaviors) {
			Long userId = behavior.getUserId();
			Long productId = behavior.getProductId();
			int score = behavior.getBehaviorScore(); // 浏览=2、收藏=3、购物车=4、购买=5

			// 累加用户对商品的总分（不存在则初始化，存在则累加）
			userProductTotalScore.computeIfAbsent(userId, k -> new HashMap<>())
					.merge(productId, score, Integer::sum);
		}

		// 标准化评分（归一化到0~5区间，避免总分过高）
		Map<Long, Map<Long, Double>> userProductMatrix = new HashMap<>();
		int maxSingleBehaviorScore = 5; // 单个行为的最高分（购买=5）
		for (Map.Entry<Long, Map<Long, Integer>> entry : userProductTotalScore.entrySet()) {
			Long userId = entry.getKey();
			Map<Long, Integer> productScores = entry.getValue();

			Map<Long, Double> normalizedScores = new HashMap<>();
			for (Map.Entry<Long, Integer> productEntry : productScores.entrySet()) {
				Long productId = productEntry.getKey();
				int totalScore = productEntry.getValue();

				// 归一化公式：(实际总分/最大可能总分)*5，且不超过5
				double normalizedScore = Math.min((totalScore / (double) maxSingleBehaviorScore) * 5, 5);
				normalizedScores.put(productId, normalizedScore);
			}
			userProductMatrix.put(userId, normalizedScores);
		}

		return userProductMatrix;
	}

	@Override
	public Map<Long, Double> getTopNSimilarUsers(Long targetUserId, int topN) {
		// 获取用户-商品评分矩阵
		Map<Long, Map<Long, Double>> matrix = buildUserProductScoreMatrix();
		Map<Long, Double> targetUserScores = matrix.getOrDefault(targetUserId, new HashMap<>());
		if (CollectionUtils.isEmpty(targetUserScores)) {
			log.warn("目标用户{}无行为数据，无法计算相似用户", targetUserId);
			return new HashMap<>();
		}

		// 计算目标用户与其他所有用户的余弦相似度
		Map<Long, Double> userSimilarity = new HashMap<>();
		for (Map.Entry<Long, Map<Long, Double>> entry : matrix.entrySet()) {
			Long otherUserId = entry.getKey();
			if (otherUserId.equals(targetUserId)) {
				continue; // 跳过自己
			}

			Map<Long, Double> otherUserScores = entry.getValue();
			double similarity = similarityCalculator.cosineSimilarity(targetUserScores, otherUserScores);
			if (similarity > 0) { // 只保留正相似的用户
				userSimilarity.put(otherUserId, similarity);
			}
		}

		// 按相似度降序，取TopN相似用户（LinkedHashMap保证顺序）
		return userSimilarity.entrySet().stream()
				.sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
				.limit(topN)
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> a, // 重复key时保留第一个（理论上不会重复）
						LinkedHashMap::new // 保证有序
				));
	}

	@Override
	public List<Long> recommendByUserCF(Long targetUserId, int topN) {
		// 获取目标用户的Top10相似用户，暂不调整
		Map<Long, Double> similarUsers = getTopNSimilarUsers(targetUserId, 10);
		if (CollectionUtils.isEmpty(similarUsers)) {
			log.warn("用户{}无相似用户，UserCF推荐为空", targetUserId);
			return recommendByUserProfile(targetUserId, topN);
		}

		// 获取目标用户已交互的商品（避免重复推荐）
		Set<Long> targetUserInteractedProducts = userBehaviorService.listInteractedProductIds(targetUserId);

		// 收集相似用户喜欢的商品，计算推荐得分（相似度*商品评分）
		Map<Long, Double> productRecommendScore = new HashMap<>();
		Map<Long, Map<Long, Double>> matrix = buildUserProductScoreMatrix();

		for (Map.Entry<Long, Double> entry : similarUsers.entrySet()) {
			Long similarUserId = entry.getKey();
			double similarity = entry.getValue();
			Map<Long, Double> similarUserScores = matrix.getOrDefault(similarUserId, new HashMap<>());

			for (Map.Entry<Long, Double> productEntry : similarUserScores.entrySet()) {
				Long productId = productEntry.getKey();
				if (targetUserInteractedProducts.contains(productId)) {
					continue; // 跳过已交互商品
				}

				double score = productEntry.getValue();
				// 推荐得分 = 相似度 * 商品评分（加权，更相似的用户权重更高）
				productRecommendScore.merge(productId, similarity * score, Double::sum);
			}
		}

		// 按推荐得分降序，取TopN商品
		List<Long> recommendedProducts = productRecommendScore.entrySet().stream()
				.sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
				.limit(topN)
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());

		// 如果推荐结果为空，使用用户画像推荐
		if (recommendedProducts.isEmpty()) {
			return recommendByUserProfile(targetUserId, topN);
		}

		return recommendedProducts;
	}

	// ====================== ItemCF 相关 ======================
	@Override
	public Map<Long, Map<Long, Double>> buildProductUserScoreMatrix() {
		// 获取用户-商品矩阵
		Map<Long, Map<Long, Double>> userProductMatrix = buildUserProductScoreMatrix();
		if (CollectionUtils.isEmpty(userProductMatrix)) {
			return new HashMap<>();
		}

		// 转置为商品-用户矩阵（核心：行和列互换）
		Map<Long, Map<Long, Double>> productUserMatrix = new HashMap<>();
		for (Map.Entry<Long, Map<Long, Double>> entry : userProductMatrix.entrySet()) {
			Long userId = entry.getKey();
			Map<Long, Double> productScores = entry.getValue();

			for (Map.Entry<Long, Double> productEntry : productScores.entrySet()) {
				Long productId = productEntry.getKey();
				double score = productEntry.getValue();

				// 转置：商品ID为key，用户ID和评分为value
				productUserMatrix.computeIfAbsent(productId, k -> new HashMap<>())
						.put(userId, score);
			}
		}

		return productUserMatrix;
	}

	@Override
	public Map<Long, Double> getTopNSimilarProducts(Long targetProductId, int topN) {
		// 获取商品-用户评分矩阵
		Map<Long, Map<Long, Double>> matrix = buildProductUserScoreMatrix();
		Map<Long, Double> targetProductScores = matrix.getOrDefault(targetProductId, new HashMap<>());
		if (CollectionUtils.isEmpty(targetProductScores)) {
			log.warn("目标商品{}无交互数据，无法计算相似商品", targetProductId);
			return new HashMap<>();
		}

		// 计算目标商品与其他所有商品的余弦相似度
		Map<Long, Double> productSimilarity = new HashMap<>();
		for (Map.Entry<Long, Map<Long, Double>> entry : matrix.entrySet()) {
			Long otherProductId = entry.getKey();
			if (otherProductId.equals(targetProductId)) {
				continue; // 跳过自己
			}

			Map<Long, Double> otherProductScores = entry.getValue();
			double similarity = similarityCalculator.cosineSimilarity(targetProductScores, otherProductScores);
			if (similarity > 0) { // 只保留正相似的商品
				productSimilarity.put(otherProductId, similarity);
			}
		}

		// 按相似度降序，取TopN相似商品
		return productSimilarity.entrySet().stream()
				.sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
				.limit(topN)
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> a,
						LinkedHashMap::new
				));
	}

	@Override
    public List<Long> getHotProducts(Integer limit) {
		int topN = limit == null || limit < 1 ? 10 : limit;
		Optional<List<Long>> cached = recommendCacheService.getHot(topN);
		if (cached.isPresent() && !cached.get().isEmpty()) {
			return cached.get();
		}
        List<Long> hotProductIds = loadHotProducts(topN);
		if (!hotProductIds.isEmpty()) {
			recommendCacheService.putHot(topN, hotProductIds);
		}
        return hotProductIds;
    }

    @Override
    public List<Long> recommendByItemCF(Long targetUserId, int topN) {
        // 获取目标用户已交互的商品（取Top5作为基准商品，可调整）
        List<Long> targetUserInteractedProducts = userBehaviorService.listInteractedProductIds(targetUserId)
                .stream().limit(5).collect(Collectors.toList());
		if (CollectionUtils.isEmpty(targetUserInteractedProducts)) {
			log.warn("用户{}无交互商品，ItemCF推荐为空", targetUserId);
			return recommendByUserProfile(targetUserId, topN);
		}

		// 收集所有基准商品的相似商品，计算推荐得分
		Map<Long, Double> productRecommendScore = new HashMap<>();
		Set<Long> interactedProducts = new HashSet<>(targetUserInteractedProducts);

		for (Long productId : targetUserInteractedProducts) {
			// 获取该商品的Top10相似商品
			Map<Long, Double> similarProducts = getTopNSimilarProducts(productId, 10);
			for (Map.Entry<Long, Double> entry : similarProducts.entrySet()) {
				Long similarProductId = entry.getKey();
				if (interactedProducts.contains(similarProductId)) {
					continue; // 跳过已交互商品
				}

				double similarity = entry.getValue();
				// 推荐得分 = 相似度累加（多个基准商品的相似商品会叠加得分）
				productRecommendScore.merge(similarProductId, similarity, Double::sum);
			}
		}

		// 按推荐得分降序，取TopN商品
		List<Long> recommendedProducts = productRecommendScore.entrySet().stream()
				.sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
				.limit(topN)
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());

		// 如果推荐结果为空，使用用户画像推荐
		if (recommendedProducts.isEmpty()) {
			return recommendByUserProfile(targetUserId, topN);
		}

		return recommendedProducts;
	}

	/**
	 * 基于用户画像的标签推荐（Top10）
	 */
	@Override
    public List<Long> recommendByUserProfile(Long userId, int topN) {
        // 1. 查询用户高权重标签（TOP5）
        List<Long> topTagIds = userProfileMapper.selectTopNTagIdsByUser(userId, 5);
        if (topTagIds.isEmpty()) {
            log.warn("用户[{}]无有效画像标签，返回热门商品", userId);
            return getHotProducts(topN);
        }

        // 2. 查询用户高权重标签（获取权重信息）
        List<UserProfile> topTags = userProfileMapper.selectTopNByUser(userId, 5);

        // 3. 按标签权重排序，取关联商品
        Set<Long> recommendProductIds = new HashSet<>();
        for (int i = 0; i < topTagIds.size(); i++) {
            Long tagId = topTagIds.get(i);
            UserProfile profile = topTags.get(i);
            // 查标签关联的商品ID
            Set<Long> productIds = productTagMapper.selectProductIdsByTagId(tagId);
            // 按标签权重过滤（权重越高，取越多商品）
            int takeCount = (int) (profile.getTagWeight().multiply(new BigDecimal(10))).intValue();
            recommendProductIds.addAll(
                    productIds.stream().limit(takeCount).collect(Collectors.toList())
            );
        }

        // 4. 去重+返回TopN
        return recommendProductIds.stream().limit(topN).collect(Collectors.toList());
    }

	@Override
	public List<Long> recommendSimilarProducts(Long productId, int topN) {
		Optional<List<Long>> cached = recommendCacheService.getSimilar(productId, topN);
		if (cached.isPresent() && !cached.get().isEmpty()) {
			return cached.get();
		}

		List<Long> result = loadSimilarProducts(productId, topN);
		if (!result.isEmpty()) {
			recommendCacheService.putSimilar(productId, topN, result);
		}
		return result;
	}

	@Override
	public PersonalizedRecommendResultVo recommendPersonalized(Long userId, int topN) {
		if (userId == null || topN < 1) {
			return PersonalizedRecommendResultVo.builder()
					.productIds(List.of())
					.algorithm("NONE")
					.variant("")
					.cacheHit(false)
					.build();
		}

		String variant = abExperimentService.assignVariant(userId);
		boolean useMf = abExperimentService.useMfEnhancement(variant);

		Optional<RecommendCacheEntryVo> cached = recommendCacheService.getPersonalized(userId, topN, variant);
		if (cached.isPresent() && cached.get().getProductIds() != null && !cached.get().getProductIds().isEmpty()) {
			PersonalizedRecommendResultVo hit = PersonalizedRecommendResultVo.builder()
					.productIds(cached.get().getProductIds())
					.algorithm(cached.get().getAlgorithm())
					.variant(variant)
					.cacheHit(true)
					.build();
			exposureService.logExposureAsync(userId, variant, hit.getAlgorithm(), hit.getProductIds());
			return hit;
		}

		Set<Long> interacted = userBehaviorService.listInteractedProductIds(userId);
		PersonalizedRecommendResultVo result;
		if (interacted.size() < COLD_START_MIN_INTERACTIONS) {
			result = buildColdStartResult(userId, topN, interacted, variant);
		} else {
			List<Long> ranked = recommendBlended(userId, topN, interacted, useMf);
			if (ranked.isEmpty()) {
				result = buildColdStartResult(userId, topN, interacted, variant);
			} else {
				result = PersonalizedRecommendResultVo.builder()
						.productIds(ranked)
						.algorithm(useMf ? "BLENDED_MF" : "BLENDED")
						.variant(variant)
						.cacheHit(false)
						.build();
			}
		}

		if (!result.getProductIds().isEmpty()) {
			recommendCacheService.putPersonalized(userId, topN, variant,
					result.getProductIds(), result.getAlgorithm());
			exposureService.logExposureAsync(userId, variant, result.getAlgorithm(), result.getProductIds());
		}
		return result;
	}

	@Override
	public List<Long> rankForEvaluation(Long userId, int topN, Set<Long> simulatedInteracted, boolean useMf) {
		Set<Long> interacted = simulatedInteracted == null ? Set.of() : simulatedInteracted;
		if (interacted.size() < COLD_START_MIN_INTERACTIONS) {
			return recommendColdStart(userId, topN, interacted);
		}
		List<Long> ranked = recommendBlended(userId, topN, interacted, useMf);
		if (ranked.isEmpty()) {
			return recommendColdStart(userId, topN, interacted);
		}
		return ranked;
	}

	@Override
	public void trainMatrixFactorizationModel() {
		recommendMfService.trainAndStore(buildUserProductScoreMatrix());
		productEmbeddingRecallService.rebuildIndex();
	}

	private PersonalizedRecommendResultVo buildColdStartResult(Long userId, int topN, Set<Long> interacted, String variant) {
		List<Long> productIds = recommendColdStart(userId, topN, interacted);
		return PersonalizedRecommendResultVo.builder()
				.productIds(productIds)
				.algorithm(productIds.isEmpty() ? "NONE" : "COLD_START")
				.variant(variant)
				.cacheHit(false)
				.build();
	}

	/**
	 * v3 融合排序：CF + 画像 +（实验组）MF + 标签向量
	 */
	private List<Long> recommendBlended(Long userId, int topN, Set<Long> interacted, boolean useMf) {
		RecommendCacheProperties.Blend blend = recommendCacheProperties.getBlend();
		Map<Long, Double> merged = new HashMap<>();
		mergeScores(merged, scoreByItemCF(userId, interacted), blend.getItemCfWeight());
		mergeScores(merged, scoreByUserCF(userId, interacted), blend.getUserCfWeight());
		mergeScores(merged, scoreByUserProfile(userId), blend.getProfileWeight());

		if (useMf && recommendCacheProperties.getMf().isEnabled()) {
			Set<Long> candidates = loadCandidateProducts(interacted);
			mergeScores(merged, normalizeScores(recommendMfService.scoreUser(userId, candidates)), blend.getMfWeight());
			mergeScores(merged, normalizeScores(
					productEmbeddingRecallService.scoreForUser(userId, interacted, candidates)), blend.getEmbeddingWeight());
		}

		if (merged.isEmpty()) {
			return List.of();
		}

		return merged.entrySet().stream()
				.filter(e -> !interacted.contains(e.getKey()))
				.sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
				.limit(topN)
				.map(Map.Entry::getKey)
				.collect(Collectors.toList());
	}

	private Set<Long> loadCandidateProducts(Set<Long> interacted) {
		int limit = recommendCacheProperties.getMf().getCandidateLimit();
		List<Long> all = productMapper.selectAllProductIds();
		if (all == null || all.isEmpty()) {
			return Set.of();
		}
		return all.stream()
				.filter(id -> interacted == null || !interacted.contains(id))
				.limit(limit)
				.collect(Collectors.toSet());
	}

	private Map<Long, Double> normalizeScores(Map<Long, Double> scores) {
		if (scores == null || scores.isEmpty()) {
			return Map.of();
		}
		double max = scores.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
		if (max <= 0) {
			return scores;
		}
		Map<Long, Double> normalized = new HashMap<>();
		for (Map.Entry<Long, Double> entry : scores.entrySet()) {
			normalized.put(entry.getKey(), entry.getValue() / max);
		}
		return normalized;
	}

	private void mergeScores(Map<Long, Double> target, Map<Long, Double> source, double weight) {
		if (source == null || source.isEmpty() || weight <= 0) {
			return;
		}
		for (Map.Entry<Long, Double> entry : source.entrySet()) {
			target.merge(entry.getKey(), entry.getValue() * weight, Double::sum);
		}
	}

	private Map<Long, Double> scoreByItemCF(Long userId, Set<Long> interacted) {
		List<Long> seedProducts = interacted.stream().limit(5).collect(Collectors.toList());
		if (seedProducts.isEmpty()) {
			return Map.of();
		}

		Map<Long, Double> scores = new HashMap<>();
		for (Long productId : seedProducts) {
			Map<Long, Double> similarProducts = getTopNSimilarProducts(productId, 10);
			for (Map.Entry<Long, Double> entry : similarProducts.entrySet()) {
				if (interacted.contains(entry.getKey())) {
					continue;
				}
				scores.merge(entry.getKey(), entry.getValue(), Double::sum);
			}
		}
		return scores;
	}

	private Map<Long, Double> scoreByUserCF(Long userId, Set<Long> interacted) {
		Map<Long, Double> similarUsers = getTopNSimilarUsers(userId, 10);
		if (similarUsers.isEmpty()) {
			return Map.of();
		}

		Map<Long, Map<Long, Double>> matrix = buildUserProductScoreMatrix();
		Map<Long, Double> scores = new HashMap<>();
		for (Map.Entry<Long, Double> userEntry : similarUsers.entrySet()) {
			Map<Long, Double> userScores = matrix.getOrDefault(userEntry.getKey(), Map.of());
			double similarity = userEntry.getValue();
			for (Map.Entry<Long, Double> productEntry : userScores.entrySet()) {
				if (interacted.contains(productEntry.getKey())) {
					continue;
				}
				scores.merge(productEntry.getKey(), similarity * productEntry.getValue(), Double::sum);
			}
		}
		return scores;
	}

	private Map<Long, Double> scoreByUserProfile(Long userId) {
		List<UserProfile> topTags = userProfileMapper.selectTopNByUser(userId, 5);
		if (topTags.isEmpty()) {
			return Map.of();
		}

		Map<Long, Double> scores = new HashMap<>();
		for (UserProfile profile : topTags) {
			if (profile.getTag() == null || profile.getTagWeight() == null) {
				continue;
			}
			double weight = profile.getTagWeight().doubleValue();
			Set<Long> productIds = productTagMapper.selectProductIdsByTagId(profile.getTag().getId());
			for (Long productId : productIds) {
				scores.merge(productId, weight, Double::sum);
			}
		}
		return scores;
	}

	/**
	 * REC-03 冷启动：热门 + 浏览过的分类补全
	 */
	private List<Long> recommendColdStart(Long userId, int topN, Set<Long> interacted) {
		LinkedHashSet<Long> result = new LinkedHashSet<>();
		int hotCount = Math.max(1, (int) Math.ceil(topN * 0.6));
		loadHotProducts(hotCount).stream()
				.filter(id -> !interacted.contains(id))
				.forEach(result::add);

		recommendByBrowsedCategories(userId, topN, interacted).forEach(result::add);

		if (result.size() < topN) {
			loadHotProducts(topN).stream()
					.filter(id -> !interacted.contains(id))
					.forEach(result::add);
		}

		return result.stream().limit(topN).collect(Collectors.toList());
	}

	private List<Long> recommendByBrowsedCategories(Long userId, int topN, Set<Long> interacted) {
		List<Long> seedProducts = userBehaviorService.listInteractedProductIds(userId).stream()
				.limit(3)
				.collect(Collectors.toList());
		if (seedProducts.isEmpty()) {
			return List.of();
		}

		Set<Long> categoryIds = new LinkedHashSet<>();
		for (Long productId : seedProducts) {
			Long categoryId = productMapper.selectCategoryIdByProductId(productId);
			if (categoryId != null) {
				categoryIds.add(categoryId);
			}
		}

		LinkedHashSet<Long> result = new LinkedHashSet<>();
		int perCategory = Math.max(1, topN / Math.max(1, categoryIds.size()));
		for (Long categoryId : categoryIds) {
			List<Long> ids = productMapper.selectTopNProductIdsByCategoryId(categoryId, perCategory);
			for (Long id : ids) {
				if (!interacted.contains(id)) {
					result.add(id);
				}
			}
		}
		return new ArrayList<>(result);
	}

	private List<Long> loadSimilarProducts(Long productId, int topN) {
		List<ItemSimilarity> similarities = itemSimilarityMapper.selectByItemAId(productId);
		if (similarities.isEmpty()) {
			log.warn("商品[{}]无相似商品，返回热门商品", productId);
			return loadHotProducts(topN);
		}

		return similarities.stream()
				.sorted((s1, s2) -> s2.getSimilarityScore().compareTo(s1.getSimilarityScore()))
				.map(similarity -> similarity.getItemB().getId())
				.limit(topN)
				.collect(Collectors.toList());
	}

	private List<Long> loadHotProducts(int topN) {
		try {
			List<Long> hotProductIds = productMapper.selectTopNSalesProducts(topN);
			if (!CollectionUtils.isEmpty(hotProductIds)) {
				return hotProductIds;
			}
		} catch (Exception e) {
			log.error("获取热门商品失败", e);
		}

		try {
			List<Long> allProductIds = productMapper.selectAllProductIds();
			return allProductIds.stream().limit(topN).collect(Collectors.toList());
		} catch (Exception e) {
			log.error("获取所有商品失败", e);
		}

		return new ArrayList<>();
	}

	/**
	 * 计算商品相似度（定期任务调用，写入item_similarity表）
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void calculateItemSimilarity() {
		log.info("开始计算商品相似度...");
		LocalDateTime now = LocalDateTime.now();

		// 1. 查所有商品ID
		List<Long> allProductIds = productMapper.selectAllProductIds();
		log.info("获取到{}个商品ID", allProductIds.size());

		// 2. 遍历计算两两相似度（基于共同标签的Jaccard相似度）
		for (int i = 0; i < allProductIds.size(); i++) {
			Long itemAId = allProductIds.get(i);
			Set<Long> tagsA = productTagMapper.selectTagIdsByProductId(itemAId);

			for (int j = i + 1; j < allProductIds.size(); j++) {
				Long itemBId = allProductIds.get(j);
				Set<Long> tagsB = productTagMapper.selectTagIdsByProductId(itemBId);

				// 计算Jaccard相似度：|A∩B| / |A∪B|
				BigDecimal similarity = calculateJaccardSimilarity(tagsA, tagsB);

				// 只保存相似度大于0的记录
				if (similarity.compareTo(BigDecimal.ZERO) > 0) {
					// 创建商品对象（只设置ID，避免加载过多数据）
					Product productA = new Product();
					productA.setId(itemAId);

					Product productB = new Product();
					productB.setId(itemBId);

					// 写入item_similarity表
					ItemSimilarity similarityEntity = new ItemSimilarity();
					similarityEntity.setItemA(productA);
					similarityEntity.setItemB(productB);
					similarityEntity.setSimilarityScore(similarity);
					similarityEntity.setCalcTime(now);

					// 先删除已存在的记录，再插入新记录
					// 这里简化处理，实际项目中可能需要更复杂的更新逻辑
					itemSimilarityMapper.delete(new QueryWrapper<ItemSimilarity>()
							.eq("item_a_id", itemAId)
							.eq("item_b_id", itemBId));
					itemSimilarityMapper.insert(similarityEntity);
				}
			}
		}

		log.info("商品相似度计算完成");
		recommendCacheService.invalidateAll();
	}

	// ===================== 工具方法 =====================
	/**
	 * 计算Jaccard相似度（标签交集/并集）
	 */
	private BigDecimal calculateJaccardSimilarity(Set<Long> setA, Set<Long> setB) {
		if (setA.isEmpty() && setB.isEmpty()) {
			return BigDecimal.ZERO;
		}

		// 计算交集大小
		Set<Long> intersection = new HashSet<>(setA);
		intersection.retainAll(setB);
		int intersectionSize = intersection.size();

		// 计算并集大小
		Set<Long> union = new HashSet<>(setA);
		union.addAll(setB);
		int unionSize = union.size();

		return new BigDecimal(intersectionSize).divide(new BigDecimal(unionSize), 4, RoundingMode.HALF_UP);
	}
}
