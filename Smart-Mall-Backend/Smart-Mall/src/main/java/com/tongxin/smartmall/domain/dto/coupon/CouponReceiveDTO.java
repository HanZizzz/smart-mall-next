package com.tongxin.smartmall.domain.dto.coupon;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponReceiveDTO {

	@NotBlank(message = "券码不能为空")
	private String couponCode;
}
