package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: RefundedHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:22
 * @Description: 已退款状态处理器
 */
@Slf4j
@Component
public class RefundedHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入已退款状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());

        // TODO: 发送退款成功通知
        // TODO: 恢复库存（如果未恢复）
        // TODO: 更新用户行为数据
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出已退款状态 | 订单号：{}", order.getOrderNo());
        // 已退款状态是终态，通常不会再转换
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 已退款状态不允许取消
        return false;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 已退款状态不允许再次退款
        return false;
    }
}
