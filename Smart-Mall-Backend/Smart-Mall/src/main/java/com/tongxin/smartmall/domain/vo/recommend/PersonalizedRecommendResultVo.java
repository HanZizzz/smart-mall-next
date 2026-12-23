package com.tongxin.smartmall.domain.vo.recommend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 个性化推荐内部结果（含算法来源与缓存命中）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalizedRecommendResultVo {

	private List<Long> productIds = new ArrayList<>();
	private String algorithm;
	private String variant;
	private boolean cacheHit;
}
