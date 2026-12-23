package com.tongxin.smartmall.domain.bo.cart;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Title: CartCheckoutBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.cart
 * @Date: 2026/3/8 15:30
 * @Description: 购物车结算业务对象
 */
@Data
public class CartCheckoutBo {

    /**
     * 用户ID（从Token中获取）
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 地址ID
     */
    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    /**
     * 购物车ID列表
     */
    @NotEmpty(message = "购物车ID列表不能为空")
    private List<Long> cartIds;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 客户端IP地址
     */
    private String ip;

    /**
     * 使用的用户优惠券 ID（user_coupon.id）
     */
    private Long userCouponId;

    /** 团购等活动 ID */
    private Long activityId;

    /** 参与已有拼团时传入团号 */
    private String groupNo;
}
