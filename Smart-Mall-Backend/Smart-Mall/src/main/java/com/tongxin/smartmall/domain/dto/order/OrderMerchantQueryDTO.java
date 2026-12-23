package com.tongxin.smartmall.domain.dto.order;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Title: OrderMerchantQueryDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/3/30 10:29
 * @Description: 商家查询订单dto
 */
@Data
public class OrderMerchantQueryDTO {

//	@NotNull(message = ValidationMessages.ORDER_ID_IS_NULL)
	private String orderNo;// 订单号

	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	private Long productId;

	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	private Long userId;// 被查询订单用户的id

	private Byte orderStatus;

	private String productName;

	private String trackingNo;// 物流单号

	private LocalDateTime paidTime;

	private LocalDateTime shippedTime;// 发货时间

	private LocalDateTime completedTime;// 完成时间

	private LocalDateTime cancelTime;// 取消时间
}
