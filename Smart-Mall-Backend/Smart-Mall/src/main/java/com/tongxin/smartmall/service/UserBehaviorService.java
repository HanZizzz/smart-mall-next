package com.tongxin.smartmall.service;

import com.tongxin.smartmall.domain.bo.history.BrowsingHistoryQueryBo;
import com.tongxin.smartmall.domain.vo.history.BrowsingHistoryPageVo;
import com.tongxin.smartmall.domain.model.UserBehavior;

import java.util.List;
import java.util.Set;

/**
 * @Title: UserBehaviorService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service
 * @Date: 2026/2/12 15:58
 * @Description: 用户行为服务接口
 */
public interface UserBehaviorService {

	// 查询所有有效行为（已清洗：去重、过滤异常数据）
	List<UserBehavior> listValidBehaviors();
	// 查询用户已交互的商品ID列表
	Set<Long> listInteractedProductIds(Long userId);
	// 记录用户行为（如浏览、收藏、购买）
	void recordBehavior(Long userId, Long productId, String behaviorType, int score);
	// 分页查询用户浏览历史
	BrowsingHistoryPageVo getBrowsingHistory(BrowsingHistoryQueryBo bo);
	// 删除用户单条浏览历史
	void deleteBrowsingHistory(Long userId, Long productId);
	// 清空用户浏览历史
	void clearBrowsingHistory(Long userId);
}
