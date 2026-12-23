package com.tongxin.smartmall.domain.bo.activity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ActivityCreateBo {
	private String activityCode;
	private String name;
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
	private LocalDateTime startTime;
	private LocalDateTime endTime;
}
