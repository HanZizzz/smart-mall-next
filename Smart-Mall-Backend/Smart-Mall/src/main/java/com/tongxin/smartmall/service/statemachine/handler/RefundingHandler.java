package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: RefundingHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:20
 * @Description: 退款中状态处理器
 */
@Slf4j
@Component
public class RefundingHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入退款中状态 | 订单号：{} | 退款金额：{} | 退款原因：{}",
                order.getOrderNo(), context.getRefundAmount(), context.getRefundReason());

        // TODO: 发送退款申请通知
        // TODO: 通知商家处理退款
        // TODO: 调用第三方支付平台退款接口
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出退款中状态 | 订单号：{} | 目标状态：{}",
                order.getOrderNo(), order.getOrderStatus());
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 退款中状态不允许取消
        return false;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 退款中状态不允许再次退款
        return false;
    }
}
