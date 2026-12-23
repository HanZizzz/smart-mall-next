package com.tongxin.smartmall.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Title: UserBehavior
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.model
 * @Date: 2026/2/11 20:44
 * @Description: 用户行为模型类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBehavior {
	private Long id;
	private Long userId;          // 用户ID
	private Long productId;       // 商品ID
	private Integer behaviorType; // 行为类型：1-浏览、2-加购、3-下单、4-评分、5-评论（对应UserItemInteraction的interactionType）
	private Integer behaviorScore;// 行为权重分（对应UserItemInteraction的interactionScore）
	private LocalDateTime behaviorTime;// 行为时间
}
