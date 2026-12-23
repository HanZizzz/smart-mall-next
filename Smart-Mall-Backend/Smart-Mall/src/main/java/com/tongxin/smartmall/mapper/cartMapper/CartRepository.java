package com.tongxin.smartmall.mapper.cartMapper;

import com.tongxin.smartmall.domain.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @Title: CartRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper.cartMapper
 * @Date: 2026/3/7 10:00
 * @Description: 购物车Repository
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * 查询用户购物车列表
     */
    List<Cart> findByUserIdOrderByCreateTimeDesc(Long userId);

    /**
     * 查询用户已选中的购物车商品
     */
    List<Cart> findByUserIdAndSelectedOrderByCreateTimeDesc(Long userId, Byte selected);

    /**
     * 查询用户购物车中是否已存在该商品（不考虑SKU）
     */
    Optional<Cart> findByUserIdAndProductId(Long userId, Long productId);

    /**
     * 查询用户购物车中是否已存在该商品（考虑SKU）
     */
    Optional<Cart> findByUserIdAndProductIdAndProductSku(Long userId, Long productId, String productSku);

    /**
     * 根据ID列表查询购物车商品
     */
    List<Cart> findByIdIn(List<Long> cartIds);

    /**
     * 删除用户购物车中的指定商品
     */
    void deleteByUserIdAndProductId(Long userId, Long productId);

    /**
     * 批量删除购物车商品
     */
    void deleteByIdIn(List<Long> cartIds);

    /**
     * 清空用户购物车
     */
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    /**
     * 批量删除用户购物车中的商品
     */
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.user.id = :userId AND c.product.id IN :productIds")
    void deleteByUserIdAndProductIds(@Param("userId") Long userId, @Param("productIds") List<Long> productIds);

    /**
     * 更新购物车商品选中状态
     */
    @Modifying
    @Query("UPDATE Cart c SET c.selected = :selected WHERE c.user.id = :userId AND c.product.id = :productId")
    void updateSelected(@Param("userId") Long userId, @Param("productId") Long productId, @Param("selected") Byte selected);

    /**
     * 批量更新购物车商品选中状态
     */
    @Modifying
    @Query("UPDATE Cart c SET c.selected = :selected WHERE c.user.id = :userId AND c.product.id IN :productIds")
    void updateSelectedBatch(@Param("userId") Long userId, @Param("productIds") List<Long> productIds, @Param("selected") Byte selected);

    /**
     * 全选/取消全选购物车商品
     */
    @Modifying
    @Query("UPDATE Cart c SET c.selected = :selected WHERE c.user.id = :userId")
    void updateSelectedAll(@Param("userId") Long userId, @Param("selected") Byte selected);

    /**
     * 更新购物车商品数量
     */
    @Modifying
    @Query("UPDATE Cart c SET c.quantity = :quantity WHERE c.user.id = :userId AND c.product.id = :productId")
    void updateQuantity(@Param("userId") Long userId, @Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 统计用户购物车商品数量
     */
    @Query("SELECT COUNT(c) FROM Cart c WHERE c.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    /**
     * 统计用户购物车已选商品数量
     */
    @Query("SELECT COUNT(c) FROM Cart c WHERE c.user.id = :userId AND c.selected = 1")
    long countByUserIdAndSelected(@Param("userId") Long userId);
}