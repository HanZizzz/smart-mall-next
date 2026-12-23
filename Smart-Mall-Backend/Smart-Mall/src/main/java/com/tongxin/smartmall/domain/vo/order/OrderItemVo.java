package com.tongxin.smartmall.domain.vo.order;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: OrderItemVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.order
 * @Date: 2026/3/27 14:02
 * @Description: 订单详情视图类
 */
@Data
public class OrderItemVo {
	private Long id;
	private String productSku;
	private String productName;
	private BigDecimal price;
	private Integer quantity;
	private BigDecimal subtotal;
	private String productImage;
	private LocalDateTime createTime;
}
