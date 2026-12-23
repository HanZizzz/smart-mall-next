package com.tongxin.smartmall.domain.dto.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ActivityCreateDTO {
	@NotBlank
	private String activityCode;
	@NotBlank
	private String name;
	@NotNull
	private Byte activityType;
	private Long productId;
	private String skuCode;
	private BigDecimal activityPrice;
	private Integer stockLimit;
	private BigDecimal minAmount;
	private BigDecimal discountAmount;
	private BigDecimal discountRate;
	private Integer groupSize;
	private Integer groupDurationHours;
	private String ruleJson;
	@NotNull
	private LocalDateTime startTime;
	@NotNull
	private LocalDateTime endTime;
}
