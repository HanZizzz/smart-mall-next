package com.tongxin.smartmall.service.recommend.cache;

import com.tongxin.smartmall.config.RecommendCacheProperties;
import com.tongxin.smartmall.domain.vo.recommend.RecommendCacheEntryVo;
import com.tongxin.smartmall.utils.RedisUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendCacheServiceTest {

	@Mock
	private RedisUtil redisUtil;

	private RecommendCacheProperties properties;
	private RecommendCacheService recommendCacheService;

	@BeforeEach
	void setUp() {
		properties = new RecommendCacheProperties();
		properties.getCache().setEnabled(true);
		properties.getCache().setAlgorithmVersion("v3");
		recommendCacheService = new RecommendCacheService(redisUtil, properties);
	}

	@Test
	void getPersonalized_cacheHit() {
		RecommendCacheEntryVo entry = RecommendCacheEntryVo.builder()
				.productIds(List.of(1L, 2L))
				.algorithm("BLENDED_MF")
				.build();
		when(redisUtil.get(eq(RedisUtil.RedisType.BUSINESS), any(String[].class))).thenReturn(entry);

		Optional<RecommendCacheEntryVo> result = recommendCacheService.getPersonalized(100L, 10, "B");

		assertTrue(result.isPresent());
		assertEquals("BLENDED_MF", result.get().getAlgorithm());
		assertEquals(2, result.get().getProductIds().size());
	}

	@Test
	void putPersonalized_writesRedis() {
		recommendCacheService.putPersonalized(100L, 10, "B", List.of(1L, 2L), "BLENDED_MF");

		verify(redisUtil).set(eq(RedisUtil.RedisType.BUSINESS), any(String[].class),
				any(RecommendCacheEntryVo.class), eq(30L), eq(TimeUnit.MINUTES));
	}
}
