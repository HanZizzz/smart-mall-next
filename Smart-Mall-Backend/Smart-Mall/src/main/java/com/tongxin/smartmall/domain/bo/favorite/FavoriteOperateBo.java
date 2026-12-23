package com.tongxin.smartmall.domain.bo.favorite;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: FavoriteOperateBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏操作BO
 */
@Data
public class FavoriteOperateBo {

	/**
	 * 当前用户ID
	 */
	@NotNull(message = ValidationMessages.USER_ID_IS_NULL)
	private Long userId;

	/**
	 * 商品ID
	 */
	@NotNull(message = ValidationMessages.FAVORITE_PRODUCT_ID_IS_NULL)
	private Long productId;

	/**
	 * 客户端IP
	 */
	private String ip;
}
