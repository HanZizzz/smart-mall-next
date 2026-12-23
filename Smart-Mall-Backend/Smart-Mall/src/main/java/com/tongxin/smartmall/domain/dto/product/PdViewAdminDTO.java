package com.tongxin.smartmall.domain.dto.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.NumberFormat;

import java.math.BigDecimal;

/**
 * @Title: PdViewAdminDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.product
 * @Date: 2026/2/11 15:54
 * @Description: 商品查询管理员dto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdViewAdminDTO {
	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_NUM,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageSize = 1;

	// 查询条件综合（需去除笛卡尔积）
	// 按id查询
	private Long id;
	// 按名称查询
	private String name;
	// 关键词查询
	private String description;
	// 价格查询 ±20%查询用
	@Min(value = 0, message = ValidationMessages.PRICE_MUST_BE_POSITIVE)
	@NumberFormat(style = NumberFormat.Style.NUMBER)
	private BigDecimal price;

	// 价格查询 自定义价格区间
	@Min(value = 0, message = ValidationMessages.MIN_PRICE_MUST_BE_POSITIVE)
	@NumberFormat(style = NumberFormat.Style.NUMBER)
	private BigDecimal minPrice; // 最低价
	@Min(value = 0, message = ValidationMessages.MAX_PRICE_MUST_BE_POSITIVE)
	@NumberFormat(style = NumberFormat.Style.NUMBER)
	private BigDecimal maxPrice; // 最高价
	// 分类查询
	private String categoryName;
	// 品牌查询
	private String brand;// 品牌
	private Long createBy;
}
