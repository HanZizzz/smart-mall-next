package com.tongxin.smartmall.service.product.impl;

import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.ProductSkuConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.product.ProductSkuCreateBo;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductSku;
import com.tongxin.smartmall.domain.vo.product.ProductSkuVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.productMapper.ProductRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductSkuRepository;
import com.tongxin.smartmall.service.product.ProductSkuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSkuServiceImpl implements ProductSkuService {

	private final ProductSkuRepository productSkuRepository;
	private final ProductRepository productRepository;

	@Override
	@Transactional(readOnly = true)
	public List<ProductSkuVo> listEnabledByProductId(Long productId) {
		return productSkuRepository.findByProductIdAndStatusOrderByIdAsc(productId, ProductSkuConstant.ENABLED)
				.stream()
				.map(this::toVo)
				.toList();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ProductSkuVo createSku(ProductSkuCreateBo bo) {
		productRepository.findById(bo.getProductId())
				.orElseThrow(() -> new BusinessException(BizErrorCodes.PRODUCT_NOT_FOUND,
						ServiceExMessages.PRODUCT_NOT_FOUND));

		String skuCode = bo.getSkuCode().trim().toUpperCase(Locale.ROOT);
		if (productSkuRepository.findBySkuCode(skuCode).isPresent()) {
			throw new BusinessException(BizErrorCodes.SKU_CODE_EXISTS, ServiceExMessages.SKU_CODE_EXISTS);
		}

		ProductSku sku = new ProductSku();
		sku.setProductId(bo.getProductId());
		sku.setSkuCode(skuCode);
		sku.setSpecJson(bo.getSpecJson());
		sku.setPrice(bo.getPrice());
		sku.setStock(bo.getStock());
		sku.setImage(bo.getImage());
		sku.setStatus(ProductSkuConstant.ENABLED);
		return toVo(productSkuRepository.save(sku));
	}

	@Override
	@Transactional(readOnly = true)
	public ProductSku requireEnabledSku(Long productId, String skuCode) {
		long enabledCount = productSkuRepository.countByProductIdAndStatus(productId, ProductSkuConstant.ENABLED);
		// 紧急兼容：商品未配置启用 SKU 时，忽略历史购物车里的 pro/规格文本占位值，避免无 SKU 商品下单被误判为 SKU 不存在。
		if (enabledCount <= 0) {
			return null;
		}
		if (skuCode == null || skuCode.isBlank()) {
			throw new BusinessException(BizErrorCodes.SKU_REQUIRED, ServiceExMessages.SKU_REQUIRED);
		}
		String normalizedSkuCode = skuCode.trim().toUpperCase(Locale.ROOT);
		ProductSku sku = productSkuRepository.findByProductIdAndSkuCode(productId, normalizedSkuCode)
				.orElseGet(() -> {
					List<ProductSku> enabledSkus = productSkuRepository.findByProductIdAndStatusOrderByIdAsc(productId, ProductSkuConstant.ENABLED);
					// 紧急兼容：历史购物车曾保存过 pro/规格文本/小写编码，结算时会误判 SKU 不存在；仅单 SKU 商品可安全兜底到唯一启用 SKU。
					if (enabledSkus.size() == 1) {
						ProductSku fallbackSku = enabledSkus.get(0);
						log.warn("历史购物车SKU编码不匹配，临时兜底到唯一启用SKU | productId={} | inputSku={} | fallbackSku={}",
								productId, skuCode, fallbackSku.getSkuCode());
						return fallbackSku;
					}
					throw new BusinessException(BizErrorCodes.SKU_NOT_FOUND, ServiceExMessages.SKU_NOT_FOUND);
				});
		if (!Objects.equals(ProductSkuConstant.ENABLED, sku.getStatus())) {
			throw new BusinessException(BizErrorCodes.SKU_DISABLED, ServiceExMessages.SKU_DISABLED);
		}
		if (!sku.getProductId().equals(productId)) {
			throw new BusinessException(BizErrorCodes.SKU_NOT_FOUND, ServiceExMessages.SKU_NOT_FOUND);
		}
		return sku;
	}

	@Override
	@Transactional(readOnly = true)
	public void validateStock(Long productId, String skuCode, int quantity) {
		if (skuCode == null || skuCode.isBlank()) {
			return;
		}
		ProductSku sku = requireEnabledSku(productId, skuCode);
		// 紧急兼容：无启用 SKU 的商品不走 SKU 库存表，避免历史占位 productSku 触发空指针或误报。
		if (sku == null) {
			return;
		}
		if (sku.getStock() < quantity) {
			throw new BusinessException(BizErrorCodes.SKU_STOCK_INSUFFICIENT, ServiceExMessages.SKU_STOCK_INSUFFICIENT);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deductStock(Long productId, String skuCode, int quantity) {
		if (skuCode == null || skuCode.isBlank() || quantity <= 0) {
			return;
		}
		ProductSku sku = requireEnabledSku(productId, skuCode);
		// 紧急兼容：无启用 SKU 的商品不走 SKU 库存表，避免历史占位 productSku 触发空指针或误报。
		if (sku == null) {
			return;
		}
		if (sku.getStock() < quantity) {
			throw new BusinessException(BizErrorCodes.SKU_STOCK_INSUFFICIENT, ServiceExMessages.SKU_STOCK_INSUFFICIENT);
		}
		sku.setStock(sku.getStock() - quantity);
		productSkuRepository.save(sku);
		log.info("扣减SKU库存 | productId={} | skuCode={} | qty={} | remain={}",
				productId, skuCode, quantity, sku.getStock());
	}

	private ProductSkuVo toVo(ProductSku sku) {
		ProductSkuVo vo = new ProductSkuVo();
		vo.setId(sku.getId());
		vo.setProductId(sku.getProductId());
		vo.setSkuCode(sku.getSkuCode());
		vo.setSpecJson(sku.getSpecJson());
		vo.setPrice(sku.getPrice());
		vo.setStock(sku.getStock());
		vo.setImage(sku.getImage());
		vo.setStatus(sku.getStatus());
		return vo;
	}
}
