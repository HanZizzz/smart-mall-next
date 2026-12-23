package com.tongxin.smartmall.domain.vo.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Title: ProductUserVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/2/10 10:16
 * @Description: 商品分页查询Vo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUserVo {
	private Long id;
	private String name;
	// 暂不显示
//	private String spuCode; // SPU编码
	private String description;
	private BigDecimal price;
	private BigDecimal originalPrice;
	private String categoryName;
	private String brand;// 品牌
	private String mainImage;
	// 暂不显示，供详情页查看
//	private String images; // 存储 JSON 字符串，如 ["url1","url2"]
}
