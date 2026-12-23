package com.tongxin.smartmall.domain.bo.activity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Data
public class ActivityCheckoutResultBo {
	/** 满减等活动优惠金额（从订单总额扣减） */
	private BigDecimal activityDiscount = BigDecimal.ZERO;
	/** cartId -> 活动单价（秒杀/团购） */
	private Map<Long, BigDecimal> cartUnitPrices = new HashMap<>();
	private Long activityId;
	private String groupNo;
}
