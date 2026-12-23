package com.tongxin.smartmall.controller.admin;

import com.tongxin.smartmall.domain.converter.coupon.DTOCouponCreateBoConverter;
import com.tongxin.smartmall.domain.dto.coupon.CouponCreateDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.coupon.CouponService;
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
@RequestMapping("/admin/coupon")
@RequiredArgsConstructor
public class CouponAdminController {

	private final CouponService couponService;

	@PostMapping
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> create(HttpServletResponse response,
	                                    @Valid @RequestBody CouponCreateDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			var bo = DTOCouponCreateBoConverter.instance.dtoToBo(dto);
			return HttpResponseEntity.ok().body(couponService.createCoupon(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("创建优惠券失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("创建失败：" + e.getMessage());
		}
	}

	@GetMapping("/list")
	@PreAuthorize("@securityExpressionUtil.hasAnyAdminRole()")
	public HttpResponseEntity<?> list(HttpServletResponse response) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			return HttpResponseEntity.ok().body(couponService.listCouponsForAdmin());
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("查询优惠券列表失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}
}
