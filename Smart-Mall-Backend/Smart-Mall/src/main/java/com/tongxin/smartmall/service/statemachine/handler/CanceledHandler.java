package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: CanceledHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:18
 * @Description: 已取消状态处理器
 */
@Slf4j
@Component
public class CanceledHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入已取消状态 | 订单号：{} | 取消原因：{}",
                order.getOrderNo(), context.getRemark());

        // TODO: 发送订单取消通知
        // TODO: 恢复库存（如果下单时已扣减）
        // TODO: 如果已支付，触发退款流程
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出已取消状态 | 订单号：{}", order.getOrderNo());
        // 已取消状态是终态，通常不会再转换
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 已取消状态不允许再次取消
        return false;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 已取消状态不允许退款
        return false;
    }
}
