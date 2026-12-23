package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdCategoryListDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto
 * @Date: 2026/2/6 16:32
 * @Description: 获取所有商品分类DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdCategoryListDTO {
	@NotNull(message = ValidationMessages.CATEGORY_PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_NUM,
			message = ValidationMessages.CATEGORY_PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.CATEGORY_PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_SIZE,
			message = ValidationMessages.CATEGORY_PAGE_SIZE_INVALID)
	private Integer pageSize = 1;
}
