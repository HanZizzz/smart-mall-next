package com.tongxin.smartmall.domain.vo.favorite;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: FavoriteItemVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏项VO
 */
@Data
public class FavoriteItemVo {

	/**
	 * 收藏ID
	 */
	private Long id;

	/**
	 * 商品ID
	 */
	private Long productId;

	/**
	 * 商品名称
	 */
	private String productName;

	/**
	 * 商品主图
	 */
	private String productImage;

	/**
	 * 当前价格
	 */
	private BigDecimal price;

	/**
	 * 原价
	 */
	private BigDecimal originalPrice;

	/**
	 * 销量
	 */
	private Long salesVolume;

	/**
	 * 收藏状态
	 */
	private Byte status;

	/**
	 * 收藏时间
	 */
	private LocalDateTime createTime;

	/**
	 * 更新时间
	 */
	private LocalDateTime updateTime;
}
