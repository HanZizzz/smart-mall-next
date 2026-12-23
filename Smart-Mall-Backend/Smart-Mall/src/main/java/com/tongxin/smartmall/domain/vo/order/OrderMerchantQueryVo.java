package com.tongxin.smartmall.domain.vo.order;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: OrderMerchantQueryVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.order
 * @Date: 2026/3/30 10:53
 * @Description: 商家查询vo
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderMerchantQueryVo {
	private Long orderInfoId;
	private Long orderItemId;
	private Long productId;
	private String productSku;
	private String productName;
	private BigDecimal productPrice;

	private Integer quantity;
	private BigDecimal subtotal;
	private String productImage;

	private String orderNo; // 雪花ID

	private Long userId;

//	private String address;

//	private BigDecimal totalAmount;
//	private BigDecimal actualAmount;
//	private BigDecimal discountAmount;

	private Byte paymentMethod;   // 0:未选 1:支付宝 2:微信
	private Byte paymentStatus;   // 0:未支付 1:已支付 2:失败
	private Byte orderStatus;     // 0-5 订单状态

	private String shippingAddress;
	private String shippingPhone;
	private String shippingName;
	private String trackingNo;
	private String remark;

	private LocalDateTime createTime;
	private LocalDateTime updateTime;
	private LocalDateTime paidTime;
	private LocalDateTime shippedTime;
	private LocalDateTime completedTime;
	private LocalDateTime cancelTime;

}
