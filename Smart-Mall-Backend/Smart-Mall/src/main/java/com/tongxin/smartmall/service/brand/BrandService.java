package com.tongxin.smartmall.service.brand;

import com.tongxin.smartmall.domain.bo.brand.BrandCreateBo;
import com.tongxin.smartmall.domain.entity.Brand;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.vo.brand.BrandVo;

import java.util.List;

public interface BrandService {

	BrandVo create(BrandCreateBo bo);

	List<BrandVo> listEnabled();

	List<BrandVo> listForAdmin();

	Brand requireEnabled(Long brandId);

	/** 商品保存时绑定品牌：优先 brandId，否则按名称查找或自动创建 */
	void bindProductBrand(Product product, Long brandId, String brandName);
}
