package com.tongxin.smartmall.domain.dto.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Title: UserConfirmReceiptDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/4/10 17:14
 * @Description: 用户确认收货dto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserConfirmReceiptDTO {
	// 订单号
	private String orderNo;
}
