package com.tongxin.smartmall.domain.vo.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 客服回复附带的可跳转商品卡片
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRecommendedProductVo {
	private Long productId;
	private String name;
	private BigDecimal price;
	private String mainImage;
	/** 前端路由路径，如 /product/12 */
	private String productPath;
}
