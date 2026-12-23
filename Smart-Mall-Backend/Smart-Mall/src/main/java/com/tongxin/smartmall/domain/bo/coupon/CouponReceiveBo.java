package com.tongxin.smartmall.domain.bo.coupon;

import lombok.Data;

@Data
public class CouponReceiveBo {

	private Long userId;
	private String couponCode;
	private String ip;
}
