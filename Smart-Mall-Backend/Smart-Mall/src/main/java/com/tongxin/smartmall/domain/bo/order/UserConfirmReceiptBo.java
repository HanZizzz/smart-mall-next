package com.tongxin.smartmall.domain.bo.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: UserConfirmReceiptBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/4/10 17:16
 * @Description: 用户确认收货bo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserConfirmReceiptBo {
	private Long userId;
	private String orderNo;
	private String ip;
}
