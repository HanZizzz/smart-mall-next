package com.tongxin.smartmall.domain.vo.search;

import com.tongxin.smartmall.domain.vo.product.ProductUserVo;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSearchItemVo extends ProductUserVo {
	private String highlightName;
}
