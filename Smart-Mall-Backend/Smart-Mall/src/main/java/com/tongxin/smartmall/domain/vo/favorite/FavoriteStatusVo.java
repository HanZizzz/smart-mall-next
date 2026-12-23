package com.tongxin.smartmall.domain.vo.favorite;

import lombok.Data;

/**
 * @Title: FavoriteStatusVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 商品收藏状态VO
 */
@Data
public class FavoriteStatusVo {

	/**
	 * 商品ID
	 */
	private Long productId;

	/**
	 * 是否已收藏
	 */
	private Boolean favorited;
}
