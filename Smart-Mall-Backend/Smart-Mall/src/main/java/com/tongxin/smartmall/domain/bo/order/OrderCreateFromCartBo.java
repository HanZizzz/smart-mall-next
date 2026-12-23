package com.tongxin.smartmall.domain.bo.order;

import lombok.Data;

import java.util.List;

/**
 * @Title: OrderCreateFromCartBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.order
 * @Date: 2026/3/5 21:35
 * @Description: 从购物车创建订单业务对象
 */
@Data
public class OrderCreateFromCartBo {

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
     * 购物车商品ID列表
     */
    private List<Long> cartIds;

    /**
     * IP地址
     */
    private String ip;

    /**
     * 用户优惠券 ID
     */
    private Long userCouponId;

    private Long activityId;

    private String groupNo;
}
