package com.tongxin.smartmall.domain.vo.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSkuVo {

	private Long id;
	private Long productId;
	private String skuCode;
	private String specJson;
	private BigDecimal price;
	private Integer stock;
	private String image;
	private Byte status;
}
