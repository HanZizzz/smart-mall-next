package com.tongxin.smartmall.domain.bo.coupon;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponPreviewBo {

	private Long userId;
	private Long userCouponId;
	private String couponCode;
	private BigDecimal orderAmount;
}
