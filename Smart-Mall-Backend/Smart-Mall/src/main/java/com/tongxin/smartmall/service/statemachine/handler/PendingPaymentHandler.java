package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: PendingPaymentHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:10
 * @Description: 待付款状态处理器
 */
@Slf4j
@Component
public class PendingPaymentHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入待付款状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());

        // TODO: 发送待付款通知
        // TODO: 启动订单超时取消定时任务（如30分钟未支付自动取消）
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出待付款状态 | 订单号：{} | 目标状态：{}",
                order.getOrderNo(), order.getOrderStatus());

        // TODO: 取消订单超时定时任务
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 待付款状态允许取消
        return true;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 待付款状态不允许退款（因为未支付）
        return false;
    }
}
