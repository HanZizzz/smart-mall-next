package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: PendingDeliveryHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:12
 * @Description: 待发货状态处理器
 */
@Slf4j
@Component
public class PendingDeliveryHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入待发货状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());

        // TODO: 发送支付成功通知
        // TODO: 通知商家准备发货
        // TODO: 扣减库存（如果下单时未扣减）
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出待发货状态 | 订单号：{} | 目标状态：{}",
                order.getOrderNo(), order.getOrderStatus());

        // 验证物流单号
        if (order.getOrderStatus() == 2 && context.getTrackingNo() == null) {
            throw new IllegalArgumentException("发货时必须提供物流单号");
        }

        // 设置物流单号
        if (context.getTrackingNo() != null) {
            order.setTrackingNo(context.getTrackingNo());
        }
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 待发货状态允许商家取消
        return true;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 待发货状态允许退款
        return true;
    }
}
