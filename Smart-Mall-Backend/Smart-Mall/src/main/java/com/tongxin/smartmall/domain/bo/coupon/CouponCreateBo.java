package com.tongxin.smartmall.domain.bo.coupon;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponCreateBo {

	private String couponCode;
	private String name;
	private Byte couponType;
	private BigDecimal discountAmount;
	private BigDecimal discountRate;
	private BigDecimal minAmount;
	private Integer totalCount;
	private Integer perUserLimit;
	private LocalDateTime startTime;
	private LocalDateTime endTime;
}
