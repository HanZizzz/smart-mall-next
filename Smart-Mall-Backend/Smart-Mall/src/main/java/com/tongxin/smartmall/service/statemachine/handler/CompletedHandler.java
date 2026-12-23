package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: CompletedHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:16
 * @Description: 已完成状态处理器
 */
@Slf4j
@Component
public class CompletedHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入已完成状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());

        // TODO: 发送交易完成通知
        // TODO: 更新用户行为数据（用于推荐系统）
        // TODO: 发送评价邀请
        // TODO: 商家结算（如果是平台模式）
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单退出已完成状态 | 订单号：{}", order.getOrderNo());
        // 已完成状态通常不会再转换，这里留空
    }

    @Override
    public boolean canCancel(OrderInfo order) {
        // 已完成状态不允许取消
        return false;
    }

    @Override
    public boolean canRefund(OrderInfo order) {
        // 已完成状态允许在售后期内退款
        // TODO: 判断是否在售后期内（如7天）
        return true;
    }
}
