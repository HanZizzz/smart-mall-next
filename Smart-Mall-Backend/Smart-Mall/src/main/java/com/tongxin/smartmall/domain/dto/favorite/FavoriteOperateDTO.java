package com.tongxin.smartmall.domain.dto.favorite;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: FavoriteOperateDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏操作DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteOperateDTO {

	/**
	 * 商品ID
	 */
	@NotNull(message = ValidationMessages.FAVORITE_PRODUCT_ID_IS_NULL)
	private Long productId;
}
