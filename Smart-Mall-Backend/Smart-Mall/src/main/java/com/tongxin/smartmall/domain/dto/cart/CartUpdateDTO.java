package com.tongxin.smartmall.domain.dto.cart;

import com.tongxin.smartmall.common.constants.ValidationMessages;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: CartUpdateDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.cart
 * @Date: 2026/3/8 14:00
 * @Description: 更新购物车商品DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartUpdateDTO {

    /**
     * 用户ID
     */
//    @NotNull(message = "用户ID不能为空")
//    private Long userId;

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
    private Byte selected;
}
