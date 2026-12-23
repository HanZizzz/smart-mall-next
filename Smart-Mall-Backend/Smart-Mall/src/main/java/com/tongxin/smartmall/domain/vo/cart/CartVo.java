package com.tongxin.smartmall.domain.vo.cart;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: CartVo
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.vo.cart
 * @Date: 2026/3/7 10:00
 * @Description: 购物车视图对象
 */
@Data
public class CartVo {

    /**
     * 购物车ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * 商品SKU规格（如：颜色:红色,尺码:XL）
     */
    private String productSku;

    /**
     * 商品价格
     */
    private BigDecimal price;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 选中状态 0-未选中 1-已选中
     */
    private Byte selected;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
