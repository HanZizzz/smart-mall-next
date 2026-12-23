package com.tongxin.smartmall.domain.bo.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSkuCreateBo {

	private Long productId;
	private String skuCode;
	private String specJson;
	private BigDecimal price;
	private Integer stock;
	private String image;
}
