package com.tongxin.smartmall.mapper.orderMapper;

import com.tongxin.smartmall.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: OrderItemRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper
 * @Date: 2026/3/10 15:00
 * @Description: 订单详情Repository
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    /**
     * 根据订单ID查询订单商品列表
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * 根据用户ID和商品ID查询订单商品
     */
    List<OrderItem> findByOrder_UserIdAndProductId(Long userId, Long productId);

//    /**
//     * 根据订单号查询订单详情列表
//     * @param oderNo
//     * @return
//     */
//    List<OrderItem> findByOrderNo(String oderNo);
}