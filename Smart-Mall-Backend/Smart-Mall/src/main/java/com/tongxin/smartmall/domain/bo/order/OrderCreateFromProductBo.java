package com.tongxin.smartmall.domain.bo.order;

import lombok.Data;

import java.util.List;

/**
 * @Title: OrderCreateFromProductBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/5 21:35
 * @Description: 从商品直接创建订单业务对象
 */
@Data
public class OrderCreateFromProductBo {

    /**
     * 当前用户ID
     */
    private Long currentUserId;

    /**
     * 收货地址ID
     */
    private Long addressId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单商品列表
     */
    private List<OrderItemBo> orderItems;

    /**
     * IP地址
     */
    private String ip;
}
