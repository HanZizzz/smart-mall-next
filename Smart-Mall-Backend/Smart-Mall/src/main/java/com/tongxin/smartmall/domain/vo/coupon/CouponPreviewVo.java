package com.tongxin.smartmall.domain.vo.coupon;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponPreviewVo {

	private Long userCouponId;
	private String couponCode;
	private String couponName;
	private BigDecimal orderAmount;
	private BigDecimal discountAmount;
	private BigDecimal payableAmount;
}
