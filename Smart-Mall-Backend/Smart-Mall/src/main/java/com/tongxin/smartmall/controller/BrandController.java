package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.converter.brand.DTOBrandCreateBoConverter;
import com.tongxin.smartmall.domain.dto.brand.BrandCreateDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.brand.BrandService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
@RequestMapping("/brand")
@RequiredArgsConstructor
public class BrandController {

	private final BrandService brandService;

	@GetMapping("/list")
	public HttpResponseEntity<?> listEnabled() {
		return HttpResponseEntity.ok().body(brandService.listEnabled());
	}

	@PostMapping("/admin")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> create(HttpServletResponse response,
	                                    @Valid @RequestBody BrandCreateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			var bo = DTOBrandCreateBoConverter.instance.dtoToBo(dto);
			return HttpResponseEntity.ok().body(brandService.create(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("创建品牌失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("创建品牌失败：" + e.getMessage());
		}
	}

	@GetMapping("/admin/list")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> listAdmin() {
		return HttpResponseEntity.ok().body(brandService.listForAdmin());
	}
}
