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
 * @Title: PdViewAdminBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.product
 * @Date: 2026/2/11 16:31
 * @Description: 商品查询管理员业务类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdViewAdminBo {
	// 分页参数
	@NotNull(message = ValidationMessages.PAGE_NUM_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_NUM,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageNum = 1;

	@NotNull(message = ValidationMessages.PAGE_SIZE_IS_NULL)
	@Min(value = ProductConstant.Product.MIN_PAGE_SIZE,
			message = ValidationMessages.PAGE_NUM_INVALID)
	private Integer pageSize = 10;

	// 筛选条件
	private Long id;                // 商品ID（精确查询）
	private String name;            // 商品名称（模糊查询）
	private String spuCode; // SPU编码
	private String description;     // 描述关键词（模糊查询）
	private BigDecimal price;       // 基准价格（±20%查询）
	private BigDecimal minPrice;    // 自定义最低价
	private BigDecimal maxPrice;    // 自定义最高价
	private BigDecimal originalPrice;
	private String categoryName;    // 分类名称（模糊查询）
	private String brand;           // 品牌（模糊查询）
	private String mainImage;
	private String images; // 存储 JSON 字符串，如 ["url1","url2"]
	// 创建人ID
	private Long createBy;

	private String ip;
}
