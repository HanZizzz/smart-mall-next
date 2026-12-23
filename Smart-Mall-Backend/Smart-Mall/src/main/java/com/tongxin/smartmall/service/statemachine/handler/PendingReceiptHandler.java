package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: PendingReceiptHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:14
 * @Description: 待收货状态处理器
 */
@Slf4j
@Component
public class PendingReceiptHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入待收货状态 | 订单号：{} | 物流单号：{}",
                order.getOrderNo(), order.getTrackingNo());

        // TODO: 发送发货通知
        // TODO: 启动自动确认收货定时任务（如7天后自动确认）
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出待收货状态 | 订单号：{} | 目标状态：{}",
                order.getOrderNo(), order.getOrderStatus());

        // TODO: 取消自动确认收货定时任务
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 待收货状态不允许取消（只能退款）
        return false;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 待收货状态允许退款
        return true;
    }
}
