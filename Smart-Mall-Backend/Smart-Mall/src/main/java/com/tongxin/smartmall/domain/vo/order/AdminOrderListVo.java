package com.tongxin.smartmall.domain.vo.order;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: AdminOrderListVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.order
 * @Date: 2026/4/9 9:25
 * @Description: 管理员查看所有订单列表VO
 */
@Data
public class AdminOrderListVo {
    // 订单ID
    private Long id;
    // 订单号
    private String orderNo;
    // 用户ID
    private Long userId;
    // 总金额
    private BigDecimal totalAmount;
    // 订单状态
    private Byte orderStatus;
    // 支付状态
    private Byte payStatus;
    // 支付时间
    private LocalDateTime paidTime;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;
    // 收货地址
    private String shippingAddress;
    // 收货人姓名
    private String receiverName;
    // 收货人电话
    private String receiverPhone;
}