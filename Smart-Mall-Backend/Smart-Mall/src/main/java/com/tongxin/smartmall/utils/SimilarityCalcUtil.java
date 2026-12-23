package com.tongxin.smartmall.utils;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Title: SimilarityCalcUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/2/11 20:46
 * @Description: 相似度计算工具类
 */
@Component
public class SimilarityCalcUtil {
	/**
	 * 余弦相似度（适合稀疏矩阵）
	 * @param vec1 向量1（如用户A的商品评分：{1:5, 2:2}）
	 * @param vec2 向量2（如用户B的商品评分：{1:4, 3:3}）
	 * @return 相似度（0~1，值越大越相似）
	 */
	public double cosineSimilarity(Map<Long, Double> vec1, Map<Long, Double> vec2) {
		if (vec1.isEmpty() || vec2.isEmpty()) {
			return 0.0;
		}
		// 计算分子：点积
		double dotProduct = 0.0;
		// 计算分母：两个向量的模长乘积
		double norm1 = 0.0;
		double norm2 = 0.0;
		// 遍历公共维度（同时有评分的商品）
		for (Map.Entry<Long, Double> entry : vec1.entrySet()) {
			Long productId = entry.getKey();
			Double score1 = entry.getValue();
			Double score2 = vec2.get(productId);
			if (score2 != null) {
				dotProduct += score1 * score2;
				norm1 += Math.pow(score1, 2);
				norm2 += Math.pow(score2, 2);
			}
		}
		// 避免除以0
		if (norm1 == 0 || norm2 == 0) {
			return 0.0;
		}
		return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
	}

	/**
	 * 皮尔逊相关系数（适合评分分布不均的场景）
	 * @param vec1 向量1
	 * @param vec2 向量2
	 * @return 相似度（-1~1，0为无相关，正数为正相关）
	 */
	public double pearsonCorrelation(Map<Long, Double> vec1, Map<Long, Double> vec2) {
		if (vec1.isEmpty() || vec2.isEmpty()) {
			return 0.0;
		}
		// 计算公共维度的评分
		double sum1 = 0.0, sum2 = 0.0;
		double sum1Sq = 0.0, sum2Sq = 0.0;
		double sumProduct = 0.0;
		int n = 0;
		for (Map.Entry<Long, Double> entry : vec1.entrySet()) {
			Long productId = entry.getKey();
			Double score1 = entry.getValue();
			Double score2 = vec2.get(productId);
			if (score2 != null) {
				sum1 += score1;
				sum2 += score2;
				sum1Sq += Math.pow(score1, 2);
				sum2Sq += Math.pow(score2, 2);
				sumProduct += score1 * score2;
				n++;
			}
		}
		if (n == 0) {
			return 0.0;
		}
		// 计算皮尔逊系数
		double numerator = sumProduct - (sum1 * sum2 / n);
		double denominator = Math.sqrt((sum1Sq - Math.pow(sum1, 2) / n) * (sum2Sq - Math.pow(sum2, 2) / n));
		if (denominator == 0) {
			return 0.0;
		}
		return numerator / denominator;
	}
}
