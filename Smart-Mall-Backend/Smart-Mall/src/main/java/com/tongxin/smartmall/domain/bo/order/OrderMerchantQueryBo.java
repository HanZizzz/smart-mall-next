package com.tongxin.smartmall.domain.bo.order;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Title: OrderMerchantQueryBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/30 10:40
 * @Description: 商家查询订单业务类
 */
@Data
public class OrderMerchantQueryBo {
	private String orderNo;// 订单号

	private Long productId;
	// 查询指定用户的订单
	private Long userId;

	private Byte orderStatus;

	private String productName;

	private String trackingNo;// 物流单号

	private LocalDateTime paidTime;

	private LocalDateTime shippedTime;// 发货时间

	private LocalDateTime completedTime;// 完成时间

	private LocalDateTime cancelTime;// 取消时间

	private String ip;
	// 该商家id
	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	private Long merchantId;
}
