package com.tongxin.smartmall.domain.vo.merchant;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MerchantProductCustomerVo {
	private Long userId;
	private String customerId;
	private String customerName;
	private String email;
	private String phone;
	private Integer totalOrders;
	private BigDecimal totalSpent;
	private Byte status;
	private LocalDateTime joinDate;
}
