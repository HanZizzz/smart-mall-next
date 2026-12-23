package com.tongxin.smartmall.domain.bo.product;

import com.tongxin.smartmall.common.constants.ProductConstant;
import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Title: ProductViewUserBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/2/10 10:25
 * @Description: 商品查看Bo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductViewUserBo {
	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_NUM,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageSize = 1;

	private String name;
	private String spuCode; // SPU编码
	private String description;
	private BigDecimal price;// ±20%查询用
	// 自定义价格区间
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	private BigDecimal originalPrice;
	private String categoryName;
	private String brand;// 品牌
	private String mainImage;
	private String images; // 存储 JSON 字符串，如 ["url1","url2"]

	private String ip;
}
