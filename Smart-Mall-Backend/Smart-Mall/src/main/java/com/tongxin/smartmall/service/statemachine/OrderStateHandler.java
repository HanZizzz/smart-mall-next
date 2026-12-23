package com.tongxin.smartmall.service.statemachine;

import com.tongxin.smartmall.domain.entity.OrderInfo;

/**
 * @Title: OrderStateHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine
 * @Date: 2026/3/5 21:05
 * @Description: 订单状态处理器接口
 */
public interface OrderStateHandler {

    /**
     * 状态进入时的处理（状态转换后执行）
     *
     * @param order   订单对象
     * @param context 上下文信息
     */
    void onEntry(OrderInfo order, StateTransitionContext context);

    /**
     * 状态退出时的处理（状态转换前执行）
     *
     * @param order   订单对象
     * @param context 上下文信息
     */
    void onExit(OrderInfo order, StateTransitionContext context);

    /**
     * 是否允许取消订单
     *
     * @param order 订单对象
     * @return true-允许取消，false-不允许取消
     */
    default boolean canCancel(OrderInfo order) {
        return false;
    }

    /**
     * 是否允许申请退款
     *
     * @param order 订单对象
     * @return true-允许退款，false-不允许退款
     */
    default boolean canRefund(OrderInfo order) {
        return false;
    }
}
