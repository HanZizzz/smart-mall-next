package com.tongxin.smartmall.domain.dto.coupon;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponCreateDTO {

	@NotBlank(message = "券码不能为空")
	private String couponCode;

	@NotBlank(message = "名称不能为空")
	private String name;

	@NotNull(message = "券类型不能为空")
	@Min(1)
	@Max(3)
	private Byte couponType;

	private BigDecimal discountAmount;

	@DecimalMin(value = "0.0001", message = "折扣率需在0-1之间")
	private BigDecimal discountRate;

	@NotNull(message = "门槛金额不能为空")
	@DecimalMin(value = "0", message = "门槛不能为负")
	private BigDecimal minAmount;

	@Min(0)
	private Integer totalCount = 0;

	@Min(1)
	private Integer perUserLimit = 1;

	@NotNull(message = "开始时间不能为空")
	private LocalDateTime startTime;

	@NotNull(message = "结束时间不能为空")
	private LocalDateTime endTime;
}
