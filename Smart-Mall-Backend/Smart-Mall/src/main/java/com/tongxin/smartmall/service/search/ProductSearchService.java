package com.tongxin.smartmall.service.search;

import com.tongxin.smartmall.domain.bo.search.ProductSearchBo;
import com.tongxin.smartmall.domain.vo.search.ProductSearchResultVo;

import java.util.List;

public interface ProductSearchService {
	ProductSearchResultVo search(ProductSearchBo bo);

	List<String> suggest(String prefix, int limit);

	String expandKeyword(String keyword);
}
