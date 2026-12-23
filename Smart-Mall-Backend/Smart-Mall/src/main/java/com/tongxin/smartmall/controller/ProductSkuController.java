package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.converter.product.DTOProductSkuCreateBoConverter;
import com.tongxin.smartmall.domain.dto.product.ProductSkuCreateDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.product.ProductSkuService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
@RequestMapping("/product-sku")
@RequiredArgsConstructor
public class ProductSkuController {

	private final ProductSkuService productSkuService;

	/** 商品详情页：查询可用 SKU 列表 */
	@GetMapping("/list")
	public HttpResponseEntity<?> listByProduct(@RequestParam @NotNull Long productId) {
		return HttpResponseEntity.ok().body(productSkuService.listEnabledByProductId(productId));
	}

	@PostMapping("/admin")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> create(HttpServletResponse response,
	                                    @Valid @RequestBody ProductSkuCreateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			var bo = DTOProductSkuCreateBoConverter.instance.dtoToBo(dto);
			return HttpResponseEntity.ok().body(productSkuService.createSku(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("创建SKU失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("创建SKU失败：" + e.getMessage());
		}
	}
}
