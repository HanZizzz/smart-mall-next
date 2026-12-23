package com.tongxin.smartmall.service.product;

import com.tongxin.smartmall.domain.bo.product.ProductSkuCreateBo;
import com.tongxin.smartmall.domain.entity.ProductSku;
import com.tongxin.smartmall.domain.vo.product.ProductSkuVo;

import java.util.List;

public interface ProductSkuService {

	List<ProductSkuVo> listEnabledByProductId(Long productId);

	ProductSkuVo createSku(ProductSkuCreateBo bo);

	/** 校验并返回可用 SKU（cart.product_sku 存 sku_code） */
	ProductSku requireEnabledSku(Long productId, String skuCode);

	void validateStock(Long productId, String skuCode, int quantity);

	void deductStock(Long productId, String skuCode, int quantity);
}
