package com.tongxin.smartmall.service.recommend.ab;

import com.tongxin.smartmall.config.RecommendCacheProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * REC-04：A/B 分流（稳定哈希分桶）
 */
@Service
@RequiredArgsConstructor
public class RecommendAbExperimentService {

	public static final String VARIANT_CONTROL = "A";
	public static final String VARIANT_TREATMENT = "B";

	private final RecommendCacheProperties properties;

	public String assignVariant(Long userId) {
		if (userId == null) {
			return VARIANT_CONTROL;
		}
		RecommendCacheProperties.Ab ab = properties.getAb();
		if (!ab.isEnabled()) {
			return VARIANT_TREATMENT;
		}
		int bucket = Math.floorMod(userId.hashCode(), 100);
		return bucket < ab.getTreatmentPercent() ? VARIANT_TREATMENT : VARIANT_CONTROL;
	}

	public boolean useMfEnhancement(String variant) {
		if (!properties.getAb().isEnabled()) {
			return properties.getMf().isEnabled();
		}
		return VARIANT_TREATMENT.equals(variant);
	}

	public String variantDescription(String variant) {
		if (VARIANT_CONTROL.equals(variant)) {
			return "对照组：协同过滤融合（不含 MF/向量）";
		}
		if (VARIANT_TREATMENT.equals(variant)) {
			return "实验组：协同过滤 + 矩阵分解 + 标签向量";
		}
		return variant;
	}
}
