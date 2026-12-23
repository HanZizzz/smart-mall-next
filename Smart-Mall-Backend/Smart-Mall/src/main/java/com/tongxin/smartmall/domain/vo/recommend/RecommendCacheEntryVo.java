package com.tongxin.smartmall.domain.vo.recommend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 推荐结果 Redis 缓存条目
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendCacheEntryVo implements Serializable {

	private List<Long> productIds = new ArrayList<>();
	private String algorithm;
}
