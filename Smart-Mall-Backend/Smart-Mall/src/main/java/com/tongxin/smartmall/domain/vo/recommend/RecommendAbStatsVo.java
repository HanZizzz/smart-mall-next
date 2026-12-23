package com.tongxin.smartmall.domain.vo.recommend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendAbStatsVo {

	private int windowDays;
	@Builder.Default
	private List<VariantStatVo> variants = new ArrayList<>();

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class VariantStatVo {
		private String variant;
		private long exposureCount;
		private String description;
	}
}
