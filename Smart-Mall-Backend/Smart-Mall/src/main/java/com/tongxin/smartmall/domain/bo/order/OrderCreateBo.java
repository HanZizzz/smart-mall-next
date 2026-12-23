package com.tongxin.smartmall.domain.bo.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: OrderCreateBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/5 21:35
 * @Description: 创建订单业务对象
 */
@Data
public class OrderCreateBo {

    /**
     * 收货地址ID
     */
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 购物车商品ID列表（从购物车创建订单时使用）
     */
    private List<Long> cartIds;

    /**
     * 订单商品列表（从商品直接创建订单时使用）
     */
    private List<OrderItemBo> orderItems;

    /**
     * 当前用户ID（从token中获取）
     */
    private Long currentUserId;

    /**
     * 客户端IP
     */
    private String ip;
}
