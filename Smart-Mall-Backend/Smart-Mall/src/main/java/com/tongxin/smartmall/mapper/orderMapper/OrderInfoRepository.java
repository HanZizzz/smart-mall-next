package com.tongxin.smartmall.mapper.orderMapper;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Title: OrderInfoRepository
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.mapper
 * @Date: 2026/3/10 15:00
 * @Description: 订单信息Repository
 */
@Repository
public interface OrderInfoRepository extends JpaRepository<OrderInfo, Long> {
	Optional<OrderInfo> findByOrderNo(String orderNo);
}
