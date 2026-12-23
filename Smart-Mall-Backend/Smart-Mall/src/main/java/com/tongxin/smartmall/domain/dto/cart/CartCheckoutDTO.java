package com.tongxin.smartmall.domain.dto.cart;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Title: CartCheckoutDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.cart
 * @Date: 2026/3/8 15:00
 * @Description: 从购物车结算DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartCheckoutDTO {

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
     * 用户优惠券 ID（结算时核销）
     */
    private Long userCouponId;

    private Long activityId;

    private String groupNo;
}
