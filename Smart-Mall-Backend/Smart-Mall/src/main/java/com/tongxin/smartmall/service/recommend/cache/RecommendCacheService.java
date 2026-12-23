package com.tongxin.smartmall.service.recommend.cache;

import com.tongxin.smartmall.config.RecommendCacheProperties;
import com.tongxin.smartmall.domain.vo.recommend.RecommendCacheEntryVo;
import com.tongxin.smartmall.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 推荐结果 Redis 缓存（REC-01，使用 business 库 DB 4）
 * <ul>
 *   <li>recommend:personalized:{ver}:{userId}:{topN}</li>
 *   <li>recommend:similar:{ver}:{productId}:{topN}</li>
 *   <li>recommend:hot:{ver}:{topN}</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendCacheService {

	private static final String PREFIX = "recommend";

	private final RedisUtil redisUtil;
	private final RecommendCacheProperties properties;

	public Optional<RecommendCacheEntryVo> getPersonalized(Long userId, int topN, String variant) {
		if (!isEnabled() || userId == null) {
			return Optional.empty();
		}
		return getEntry(keyParts("personalized", String.valueOf(userId), String.valueOf(topN), variant));
	}

	public void putPersonalized(Long userId, int topN, String variant, List<Long> productIds, String algorithm) {
		if (!isEnabled() || userId == null || productIds == null || productIds.isEmpty()) {
			return;
		}
		putEntry(keyParts("personalized", String.valueOf(userId), String.valueOf(topN), variant),
				productIds, algorithm, properties.getCache().getPersonalizedTtlMinutes());
	}

	@Deprecated
	public Optional<RecommendCacheEntryVo> getPersonalized(Long userId, int topN) {
		return getPersonalized(userId, topN, "ALL");
	}

	@Deprecated
	public void putPersonalized(Long userId, int topN, List<Long> productIds, String algorithm) {
		putPersonalized(userId, topN, "ALL", productIds, algorithm);
	}

	public Optional<List<Long>> getSimilar(Long productId, int topN) {
		if (!isEnabled() || productId == null) {
			return Optional.empty();
		}
		return getEntry(keyParts("similar", String.valueOf(productId), String.valueOf(topN)))
				.map(RecommendCacheEntryVo::getProductIds);
	}

	public void putSimilar(Long productId, int topN, List<Long> productIds) {
		if (!isEnabled() || productId == null || productIds == null || productIds.isEmpty()) {
			return;
		}
		putEntry(keyParts("similar", String.valueOf(productId), String.valueOf(topN)),
				productIds, "SIMILAR", properties.getCache().getPersonalizedTtlMinutes());
	}

	public Optional<List<Long>> getHot(int topN) {
		if (!isEnabled()) {
			return Optional.empty();
		}
		return getEntry(keyParts("hot", String.valueOf(topN)))
				.map(RecommendCacheEntryVo::getProductIds);
	}

	public void putHot(int topN, List<Long> productIds) {
		if (!isEnabled() || productIds == null || productIds.isEmpty()) {
			return;
		}
		putEntry(keyParts("hot", String.valueOf(topN)),
				productIds, "HOT", properties.getCache().getHotTtlMinutes());
	}

	public void invalidateUser(Long userId) {
		if (userId == null) {
			return;
		}
		String ver = properties.getCache().getAlgorithmVersion();
		String pattern = PREFIX + ":personalized:" + ver + ":" + userId + ":*";
		long removed = redisUtil.deletePattern(RedisUtil.RedisType.BUSINESS, pattern);
		if (removed > 0) {
			log.debug("已清除用户{}推荐缓存 {} 条", userId, removed);
		}
	}

	public void invalidateAll() {
		long removed = redisUtil.deletePattern(RedisUtil.RedisType.BUSINESS, PREFIX + ":*");
		log.info("已清除全部推荐缓存 {} 条", removed);
	}

	private boolean isEnabled() {
		return properties.getCache().isEnabled();
	}

	private Optional<RecommendCacheEntryVo> getEntry(String[] keys) {
		Object cached = redisUtil.get(RedisUtil.RedisType.BUSINESS, keys);
		if (cached instanceof RecommendCacheEntryVo entry) {
			return Optional.of(entry);
		}
		return Optional.empty();
	}

	private void putEntry(String[] keys, List<Long> productIds, String algorithm, int ttlMinutes) {
		RecommendCacheEntryVo entry = RecommendCacheEntryVo.builder()
				.productIds(List.copyOf(productIds))
				.algorithm(algorithm)
				.build();
		redisUtil.set(RedisUtil.RedisType.BUSINESS, keys, entry, ttlMinutes, TimeUnit.MINUTES);
	}

	private String[] keyParts(String scene, String... params) {
		String ver = properties.getCache().getAlgorithmVersion();
		String[] keys = new String[3 + params.length];
		keys[0] = PREFIX;
		keys[1] = scene;
		keys[2] = ver;
		System.arraycopy(params, 0, keys, 3, params.length);
		return keys;
	}
}
