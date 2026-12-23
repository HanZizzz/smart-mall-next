package com.tongxin.smartmall.domain.dto.search;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSearchDTO {
	@Min(1)
	private Integer pageNum = 1;

	@Min(1)
	@Max(100)
	private Integer pageSize = 20;

	/** 搜索关键词 q */
	private String q;
	private Long categoryId;
	private String brand;
	private BigDecimal minPrice;
	private BigDecimal maxPrice;
	/** relevance | price_asc | price_desc | sales | newest */
	private String sort = "relevance";
}
