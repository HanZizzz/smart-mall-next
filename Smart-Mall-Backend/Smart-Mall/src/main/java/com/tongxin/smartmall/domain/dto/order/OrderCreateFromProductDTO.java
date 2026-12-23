package com.tongxin.smartmall.domain.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @Title: OrderCreateFromProductDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.order
 * @Date: 2026/3/5 21:35
 * @Description: 从商品直接创建订单数据传输对象
 */
@Data
public class OrderCreateFromProductDTO {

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
     * 订单商品列表
     */
    @NotNull(message = "订单商品列表不能为空")
    private List<OrderItemDTO> orderItems;
}
