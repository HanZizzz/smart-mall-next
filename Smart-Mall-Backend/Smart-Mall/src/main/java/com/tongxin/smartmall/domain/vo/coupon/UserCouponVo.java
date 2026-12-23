package com.tongxin.smartmall.domain.vo.coupon;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserCouponVo {

	private Long userCouponId;
	private Long couponId;
	private String couponCode;
	private String name;
	private Byte couponType;
	private BigDecimal discountAmount;
	private BigDecimal discountRate;
	private BigDecimal minAmount;
	private Byte status;
	private LocalDateTime receiveTime;
	private LocalDateTime endTime;
}
