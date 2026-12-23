package com.tongxin.smartmall.domain.bo.search;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSearchBo {
	private Integer pageNum = 1;
	private Integer pageSize = 20;
	private String keyword;
	private String expandedKeyword;
	private Long categoryId;
	private String brand;
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	private String sort = "relevance";
	private Long userId;
	private String clientIp;
}
