package com.tongxin.smartmall.domain.vo.product;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Title: PdHotCategoryProductVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.product
 * @Date: 2026/4/20
 * @Description: 热门分类下的热门商品VO
 */
@Data
public class PdHotCategoryProductVo {
	@JSONField(serialize = false)
	private Long categoryId;

	private Long id;
	private String name;
	private String mainImage;
	private BigDecimal price;
}
