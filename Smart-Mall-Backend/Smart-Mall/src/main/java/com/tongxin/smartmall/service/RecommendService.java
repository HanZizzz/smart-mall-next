package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.vo.recommend.PersonalizedRecommendResultVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Title: RecommendService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/12 15:53
 * @Description: 推荐服务接口（协同过滤）
 */
public interface RecommendService {
	/**
	 * 基于用户的协同过滤推荐商品
	 * @param targetUserId 目标用户ID
	 * @param topN 推荐商品数量
	 * @return 推荐商品ID列表（按推荐度降序）
	 */
	List<Long> recommendByUserCF(Long targetUserId, int topN);

	/**
	 * 基于物品的协同过滤推荐商品（商城优先用这个）
	 * @param targetUserId 目标用户ID
	 * @param topN 推荐商品数量
	 * @return 推荐商品ID列表（按推荐度降序）
	 */
	List<Long> recommendByItemCF(Long targetUserId, int topN);

	/**
	 * 基于用户画像的推荐
	 * @param userId 用户ID
	 * @param topN 推荐商品数量
	 * @return 推荐商品ID列表
	 */
	List<Long> recommendByUserProfile(Long userId, int topN);

	/**
	 * 基于商品的相似推荐（用于商品详情页）
	 * @param productId 商品ID
	 * @param topN 推荐商品数量
	 * @return 推荐商品ID列表
	 */
	List<Long> recommendSimilarProducts(Long productId, int topN);


	// 以下是内部核心方法
	/**
	 * 构建用户-商品评分矩阵
	 */
	Map<Long, Map<Long, Double>> buildUserProductScoreMatrix();

	/**
	 * 构建商品-用户评分矩阵
	 */
	Map<Long, Map<Long, Double>> buildProductUserScoreMatrix();

	/**
	 * 获取目标用户的TopN相似用户
	 */
	Map<Long, Double> getTopNSimilarUsers(Long targetUserId, int topN);

	/**
	 * 获取目标商品的TopN相似商品
	 */
	Map<Long, Double> getTopNSimilarProducts(Long targetProductId, int topN);

	/**
	 * 计算商品相似度（定期任务调用，写入item_similarity表）
	 */
	void calculateItemSimilarity();
	
	/**
	 * 获取热门商品列表
	 */
	List<Long> getHotProducts(Integer limit);

	/**
	 * 个性化推荐（REC-01 缓存 + REC-03 冷启动 + v2 融合排序）
	 */
	PersonalizedRecommendResultVo recommendPersonalized(Long userId, int topN);

	/**
	 * 离线评估用排序（跳过缓存，可模拟训练集）
	 */
	List<Long> rankForEvaluation(Long userId, int topN, Set<Long> simulatedInteracted, boolean useMf);

	/**
	 * 训练矩阵分解模型并重建标签向量索引（REC-02）
	 */
	void trainMatrixFactorizationModel();
}
