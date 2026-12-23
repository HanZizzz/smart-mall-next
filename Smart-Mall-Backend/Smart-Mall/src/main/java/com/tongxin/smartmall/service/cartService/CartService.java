package com.tongxin.smartmall.service.cartService;

import com.tongxin.smartmall.domain.entity.Cart;
import com.tongxin.smartmall.domain.bo.cart.CartAddBo;
import com.tongxin.smartmall.domain.bo.cart.CartUpdateBo;
import com.tongxin.smartmall.domain.vo.cart.CartVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Title: CartService
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.cartService
 * @Date: 2026/3/7 10:00
 * @Description: 购物车Service接口
 */
public interface CartService {

    /**
     * 添加商品到购物车
     *
     * @param cartAddBo 购物车添加业务对象
     * @return 购物车实体
     */
    Cart addToCart(CartAddBo cartAddBo);

    /**
     * 从购物车移除商品
     *
     * @param cartIds 购物车ID列表
     */
    void removeFromCart(List<Long> cartIds);

    /**
     * 从购物车移除商品
     *
     * @param userId 用户ID
     * @param cartIds 购物车ID列表
     */
    void removeFromCart(Long userId, List<Long> cartIds);

    /**
     * 从购物车移除商品
     *
     * @param userId 用户ID
     * @param productId 商品ID
     */
    void removeFromCart(Long userId, Long productId);

    /**
     * 批量移除购物车商品
     *
     * @param userId 用户ID
     * @param productIds 商品ID列表
     */
    void batchRemoveFromCart(Long userId, List<Long> productIds);

    /**
     * 查询用户购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVo> getCartList(Long userId);

    /**
     * 查询购物车已选商品
     *
     * @param userId 用户ID
     * @return 已选商品列表
     */
    List<CartVo> getSelectedCartItems(Long userId);

    /**
     * 修改购物车商品数量
     *
     * @param cartUpdateBo 购物车更新业务对象
     */
    void updateQuantity(CartUpdateBo cartUpdateBo);

    /**
     * 修改购物车商品SKU
     *
     * @param cartUpdateBo 购物车更新业务对象
     */
    void updateSku(CartUpdateBo cartUpdateBo);

    /**
     * 修改购物车商品SKU
     *
     * @param userId 用户ID
     * @param productId 商品ID
     * @param productSku 商品SKU规格
     */
    void updateSku(Long userId, Long productId, String productSku);

    /**
     * 修改购物车商品选中状态
     *
     * @param userId 用户ID
     * @param productId 商品ID
     * @param selected 选中状态
     */
    void updateSelected(Long userId, Long productId, Byte selected);

    /**
     * 批量修改购物车商品选中状态
     *
     * @param userId 用户ID
     * @param productIds 商品ID列表
     * @param selected 选中状态
     */
    void batchUpdateSelected(Long userId, List<Long> productIds, Byte selected);

    /**
     * 修改购物车商品选中状态
     *
     * @param cartId 购物车ID
     * @param selected 选中状态 0-未选中 1-已选中
     */
    void toggleSelected(Long cartId, Boolean selected);

    /**
     * 综合更新购物车商品
     *
     * @param cartUpdateBo 购物车更新业务对象
     */
    void comprehensiveUpdate(CartUpdateBo cartUpdateBo);

    /**
     * 全选/取消全选购物车商品
     *
     * @param userId 用户ID
     * @param selected 选中状态
     */
    void toggleAllSelected(Long userId, Boolean selected);

    /**
     * 清空购物车
     *
     * @param userId 用户ID
     */
    void clearCart(Long userId);

    /**
     * 获取购物车总金额
     *
     * @param userId 用户ID
     * @return 总金额
     */
    BigDecimal getCartTotalAmount(Long userId);

    /**
     * 获取购物车已选商品总金额
     *
     * @param userId 用户ID
     * @return 已选商品总金额
     */
    BigDecimal getSelectedCartTotalAmount(Long userId);

    /**
     * 获取用户购物车中已选中的商品
     *
     * @param userId 用户ID
     * @return 已选中的购物车商品列表
     */
    List<Cart> getSelectedCartItemsEntity(Long userId);

    /**
     * 根据购物车ID列表获取购物车商品
     *
     * @param cartIds 购物车ID列表
     * @return 购物车商品列表
     */
    List<CartVo> getCartItemsByIds(List<Long> cartIds);

    /**
     * 移除购物车商品
     *
     * @param cartIds 购物车ID列表
     */
    void removeCartItems(List<Long> cartIds);
}