package com.tongxin.smartmall.domain.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Title: OrderCreateFromCartDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/3/5 21:35
 * @Description: 从购物车创建订单数据传输对象
 */
@Data
public class OrderCreateFromCartDTO {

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
     * 购物车商品ID列表
     */
    @NotNull(message = "购物车商品ID列表不能为空")
    private List<Long> cartIds;

    /** 用户优惠券 ID */
    private Long userCouponId;

    private Long activityId;

    private String groupNo;
}
