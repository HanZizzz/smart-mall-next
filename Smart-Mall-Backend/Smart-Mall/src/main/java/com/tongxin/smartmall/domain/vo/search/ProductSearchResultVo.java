package com.tongxin.smartmall.domain.vo.search;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchResultVo {
	private List<ProductSearchItemVo> records = new ArrayList<>();
	private long total;
	private long pages;
	private long current;
	private long size;
	private String keyword;
	private String expandedKeyword;
	private List<ProductSearchItemVo> recommendations = new ArrayList<>();
}
