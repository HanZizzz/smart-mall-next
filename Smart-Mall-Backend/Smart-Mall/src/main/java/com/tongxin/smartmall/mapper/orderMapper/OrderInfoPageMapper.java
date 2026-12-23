package com.tongxin.smartmall.mapper.orderMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Title: OrderInfoPageMapper
 * @Author: Assistant
 * @Package: com.tongxin.smartmall.mapper
 * @Date: 2026/3/10
 * @Description: 订单分页查询Mapper，用于MyBatis Plus风格的分页查询
 */
@Mapper
public interface OrderInfoPageMapper extends BaseMapper<OrderInfo> {

    @Select("SELECT id, order_no, user_id, address_id, total_amount, actual_amount, discount_amount, " +
            "payment_method, payment_status, order_status, shipping_address, shipping_phone, shipping_name, " +
            "tracking_no, remark, create_time, update_time, paid_time, shipped_time, completed_time, cancel_time " +
            "FROM order_info WHERE user_id = ? ORDER BY create_time DESC")
    OrderInfo selectOrderByUserId(Long userId);
}