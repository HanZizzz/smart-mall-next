package com.tongxin.smartmall.domain.vo.recommend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 矩阵分解模型（REC-02），Redis 持久化
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MfModelVo implements Serializable {

	private String version;
	private int latentDim;
	private double globalBias;
	@Builder.Default
	private Map<Long, Double> userBiases = new HashMap<>();
	@Builder.Default
	private Map<Long, Double> itemBiases = new HashMap<>();
	@Builder.Default
	private Map<Long, double[]> userFactors = new HashMap<>();
	@Builder.Default
	private Map<Long, double[]> itemFactors = new HashMap<>();
	private LocalDateTime trainedAt;
	private int sampleCount;
}
