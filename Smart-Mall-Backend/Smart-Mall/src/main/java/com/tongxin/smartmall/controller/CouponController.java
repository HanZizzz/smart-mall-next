package com.tongxin.smartmall.controller;

import com.tongxin.smartmall.domain.bo.coupon.CouponListBo;
import com.tongxin.smartmall.domain.converter.coupon.DTOCouponPreviewBoConverter;
import com.tongxin.smartmall.domain.converter.coupon.DTOCouponReceiveBoConverter;
import com.tongxin.smartmall.domain.dto.coupon.CouponPreviewDTO;
import com.tongxin.smartmall.domain.dto.coupon.CouponReceiveDTO;
import com.tongxin.smartmall.domain.http.HttpResponseEntity;
import com.tongxin.smartmall.domain.http.HttpResponseStatus;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.service.coupon.CouponService;
import com.tongxin.smartmall.service.impl.TokenWhitelistService;
import com.tongxin.smartmall.utils.ExtractTokenUtil;
import com.tongxin.smartmall.utils.IpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.CharEncoding;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Validated
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

	private final CouponService couponService;
	private final TokenWhitelistService tokenWhitelistService;

	@PostMapping("/receive")
	public HttpResponseEntity<?> receive(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    @Valid @RequestBody CouponReceiveDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		String clientIp = IpUtil.getRealIp(request);
		try {
			Long userId = getUserId(request);
			var bo = DTOCouponReceiveBoConverter.instance.dtoToBo(dto, userId, clientIp);
			return HttpResponseEntity.ok().body(couponService.receiveCoupon(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("领取优惠券失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("领取优惠券失败：" + e.getMessage());
		}
	}

	@GetMapping("/my")
	public HttpResponseEntity<?> myCoupons(HttpServletRequest request,
	                                       HttpServletResponse response,
	                                       @RequestParam(required = false) Byte status) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			CouponListBo bo = new CouponListBo();
			bo.setUserId(getUserId(request));
			bo.setStatus(status);
			return HttpResponseEntity.ok().body(couponService.listMyCoupons(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("查询我的优惠券失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("查询失败：" + e.getMessage());
		}
	}

	@PostMapping("/preview")
	public HttpResponseEntity<?> preview(HttpServletRequest request,
	                                     HttpServletResponse response,
	                                     @Valid @RequestBody CouponPreviewDTO dto) {
		response.setCharacterEncoding(CharEncoding.UTF_8);
		try {
			Long userId = getUserId(request);
			var bo = DTOCouponPreviewBoConverter.instance.dtoToBo(dto, userId);
			return HttpResponseEntity.ok().body(couponService.preview(bo));
		} catch (BusinessException e) {
			throw e;
		} catch (Exception e) {
			log.error("优惠券试算失败", e);
			response.setStatus(HttpResponseStatus.BAD_REQUEST.value());
			return HttpResponseEntity.badRequest().body("试算失败：" + e.getMessage());
		}
	}

	private Long getUserId(HttpServletRequest request) {
		String token = ExtractTokenUtil.extractToken(request);
		TokenSessionModel session = tokenWhitelistService.getSessionByToken(token);
		return session.getUserId();
	}
}
