package com.tongxin.smartmall.domain.dto.cart;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: CartRemoveDTO
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.dto.cart
 * @Date: 2026/3/8 14:00
 * @Description: 从购物车移除商品DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartRemoveDTO {

    /**
     * 购物车商品ID列表
     */
    @NotEmpty(message = "购物车商品ID列表不能为空")
    private java.util.List<Long> cartIds;
}
