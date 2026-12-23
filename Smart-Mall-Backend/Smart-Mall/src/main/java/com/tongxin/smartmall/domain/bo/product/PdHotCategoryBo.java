package com.tongxin.smartmall.domain.bo.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdHotCategoryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/4/20
 * @Description: 热门商品分类查询BO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdHotCategoryBo {
	@NotNull(message = ValidationMessages.CATEGORY_PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_NUM,
			message = ValidationMessages.CATEGORY_PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.CATEGORY_PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_SIZE,
			message = ValidationMessages.CATEGORY_PAGE_SIZE_INVALID)
	private Integer pageSize = 4;

	private String sortBy = "sales";

	@NotNull(message = ValidationMessages.HOT_CATEGORY_TOP_PRODUCT_LIMIT_IS_NULL)
	@Min(value = 1, message = ValidationMessages.HOT_CATEGORY_TOP_PRODUCT_LIMIT_INVALID)
	private Integer topProductLimit = 1;

	private String ip;
}
