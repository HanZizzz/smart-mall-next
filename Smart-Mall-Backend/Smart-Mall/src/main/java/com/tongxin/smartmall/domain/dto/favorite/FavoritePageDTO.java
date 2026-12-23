package com.tongxin.smartmall.domain.dto.favorite;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: FavoritePageDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.favorite
 * @Date: 2026/4/20 20:30
 * @Description: 收藏分页查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoritePageDTO {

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
}
