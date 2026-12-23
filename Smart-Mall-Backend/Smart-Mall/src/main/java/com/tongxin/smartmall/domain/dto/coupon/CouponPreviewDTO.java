package com.tongxin.smartmall.domain.dto.coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponPreviewDTO {

	/** 用户券 ID（与 couponCode 二选一，优先 userCouponId） */
	private Long userCouponId;

	private String couponCode;

	@NotNull(message = "订单金额不能为空")
	@DecimalMin(value = "0.01", message = "订单金额必须大于0")
	private BigDecimal orderAmount;
}
