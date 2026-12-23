package com.tongxin.smartmall.domain.dto.order;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Title: MerchantOrderListDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/4/8 21:44
 * @Description: 商家查询本店铺（本账号）下商品的订单列表
 */
@Data
public class MerchantOrderListDTO {
//	@NotNull(message = ValidationMessages.PRODUCT_ID_IS_NULL)
	private Long merchantId;
	// 商品列表
	private List<Long> productId;
	// 订单信息id列表
	private List<Long> orderInfoId;
//	private List<Long> orderItemId;
	// 订单号
	private List<String> orderNo;
	// 订单状态
	private Byte orderStatus;
	// 支付时间
	private LocalDateTime paidTime;
	private Integer pageNum = 1;
	private Integer pageSize = 10;
}
