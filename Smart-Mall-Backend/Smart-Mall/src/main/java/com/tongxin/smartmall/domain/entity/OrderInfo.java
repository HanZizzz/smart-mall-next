package com.tongxin.smartmall.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: OrderInfo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.entity
 * @Date: 2026/1/26 15:19
 * @Description: 订单信息表
 */
@Data
@Entity
@Table(name = "order_info")
@NoArgsConstructor
@AllArgsConstructor
public class OrderInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String orderNo; // 雪花ID

	@Column(name = "user_id")
	private Long userId;

	@Column(name = "address_id")
	private Long addressId;

	private BigDecimal totalAmount;
	private BigDecimal actualAmount;
	private BigDecimal discountAmount;

	@Column(name = "activity_id")
	private Long activityId;

	@Column(name = "activity_group_no", length = 32)
	private String activityGroupNo;

	private Byte paymentMethod;   // 0:未选 1:支付宝 2:微信
	private Byte paymentStatus;   // 0:未支付 1:已支付 2:失败
	private Byte orderStatus;     // 0:创建中 1:待付款 2:待发货 3:待收货 4:已完成 5:已取消 6:退款中 7:已退款 8:退款失败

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
