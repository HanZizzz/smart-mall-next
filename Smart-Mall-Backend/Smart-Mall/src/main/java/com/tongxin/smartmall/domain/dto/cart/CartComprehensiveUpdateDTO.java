package com.tongxin.smartmall.domain.dto.cart;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: CartComprehensiveUpdateDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.cart
 * @Date: 2026/3/8 14:00
 * @Description: 综合更新购物车商品DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartComprehensiveUpdateDTO {

    /**
     * 购物车ID
     */
    @NotNull(message = "购物车ID不能为空")
    private Long cartId;

    /**
     * 商品数量
     */
    @Min(value = 1, message = "商品数量至少为1")
    private Integer quantity;

    /**
     * 商品SKU规格（如：颜色:红色,尺码:XL）
     */
    private String productSku;

    /**
     * 选中状态 0-未选中 1-已选中
     */
    private Byte selected;
}
