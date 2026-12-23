package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Title: OrderStatusConstant
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/3/5 20:56
 * @Description: 订单状态常量类
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderStatusConstant {

	@Getter
	public enum OrderStatusEnum {
		CREATED(0, "创建中"),
		PENDING_PAYMENT(1, "待付款"),
		PENDING_DELIVERY(2, "待发货"),
		PENDING_RECEIPT(3, "待收货"),
		COMPLETED(4, "已完成"),
		CANCELED(5, "已取消"),
		REFUNDING(6, "退款中"),
		REFUNDED(7, "已退款"),
		REFUND_FAILED(8, "退款失败");

		private final Integer code;
		private final String desc;

		OrderStatusEnum(Integer code, String desc) {
			this.code = code;
			this.desc = desc;
		}

		public static OrderStatusEnum getByCode(Integer code) {
			for (OrderStatusEnum status : values()) {
				if (status.getCode().equals(code)) {
					return status;
				}
			}
			throw new IllegalArgumentException("无效的订单状态码：" + code);
		}
	}
}
