package com.tongxin.smartmall.domain.bo.favorite;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Title: FavoritePageBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏分页查询BO
 */
@Data
public class FavoritePageBo {

	/**
	 * 当前用户ID
	 */
	@NotNull(message = ValidationMessages.USER_ID_IS_NULL)
	private Long userId;

	/**
	 * 页码
	 */
	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum;

	/**
	 * 每页条数
	 */
	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = 1, message = ValidationMessages.PAGE_SIZE_INVALID)
	private Integer pageSize;

	/**
	 * 客户端IP
	 */
	private String ip;
}
