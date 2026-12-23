package com.tongxin.smartmall.domain.bo.order;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: MerchantOrderListBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/4/9 8:45
 * @Description: 商家订单列表bo
 */
@Data
public class MerchantOrderListBo {
	// 该商家id
	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	private Long merchantId;
	// 商品列表
	private List<Long> productId;
	// 订单号
	private List<String> orderNo;
	// 订单信息id列表
	private List<Long> orderInfoId;
	private List<Long> orderItemId;
	// 订单状态
	private Byte orderStatus;
	// 支付时间
	private LocalDateTime paidTime;
	// 发货时间
	private LocalDateTime shippedTime;
	// 完成时间
	private LocalDateTime completedTime;
	// 取消时间
	private LocalDateTime cancelTime;
	private String ip;
	private Integer pageNum = 1;
	private Integer pageSize = 10;
}
