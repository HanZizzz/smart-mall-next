package com.tongxin.smartmall.domain.bo.cart;

import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * @Title: CartAddBo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.bo.cart
 * @Date: 2026/3/7 10:00
 * @Description: 购物车添加业务对象
 */
@Data
public class CartAddBo {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 商品SKU规格（如：颜色:红色,尺码:XL）
     */
    private String productSku;

    /**
     * 商品数量
     */
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量至少为1")
    private Integer quantity;

    /**
     * 选中状态 0-未选中 1-已选中
     */
    private Byte selected = 1;

    /**
     * 客户端IP地址
     */
    private String ip;
}
