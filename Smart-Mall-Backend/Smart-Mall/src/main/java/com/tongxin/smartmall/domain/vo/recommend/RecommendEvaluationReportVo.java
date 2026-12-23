package com.tongxin.smartmall.domain.vo.recommend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * REC-04 离线评估报告
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendEvaluationReportVo {

	private int evaluatedUsers;
	private int topK;
	private MetricVo control;
	private MetricVo treatment;
	private String summary;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class MetricVo {
		private String label;
		private double hitRate;
		private double precisionAtK;
		private double recallAtK;
	}

	@Builder.Default
	private List<String> notes = new ArrayList<>();
}
