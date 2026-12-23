package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: PdHotCategoryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/4/20
 * @Description: 热门商品分类查询DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "热门商品分类查询DTO")
public class PdHotCategoryDTO {
	@NotNull(message = ValidationMessages.CATEGORY_PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_NUM,
			message = ValidationMessages.CATEGORY_PAGE_NUM_INVALID)
	@Schema(description = "页码", example = "1")
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.CATEGORY_PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Category.MIN_PAGE_SIZE,
			message = ValidationMessages.CATEGORY_PAGE_SIZE_INVALID)
	@Schema(description = "每页条数", example = "4")
	private Integer pageSize = 4;

	@Pattern(regexp = "sales|views", message = ValidationMessages.HOT_CATEGORY_SORT_BY_INVALID)
	@Schema(description = "热门排序维度：sales(销量) / views(访问量)", example = "sales")
	private String sortBy = "sales";

	@NotNull(message = ValidationMessages.HOT_CATEGORY_TOP_PRODUCT_LIMIT_IS_NULL)
	@Min(value = 1, message = ValidationMessages.HOT_CATEGORY_TOP_PRODUCT_LIMIT_INVALID)
	@Schema(description = "每个分类返回的热门商品数量", example = "1")
	private Integer topProductLimit = 1;
}
