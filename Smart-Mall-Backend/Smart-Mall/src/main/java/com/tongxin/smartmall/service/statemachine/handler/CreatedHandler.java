package com.tongxin.smartmall.service.statemachine.handler;

import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Title: CreatedHandler
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine.handler
 * @Date: 2026/3/5 21:25
 * @Description: 创建状态处理器
 */
@Slf4j
@Component
public class CreatedHandler implements OrderStateHandler {

    @Override
    public void onEntry(OrderInfo order, StateTransitionContext context) {
        log.info("订单进入创建状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());
        // 可以在这里添加创建状态的业务逻辑
    }

    @Override
    public void onExit(OrderInfo order, StateTransitionContext context) {
        log.info("订单离开创建状态 | 订单号：{} | 操作人：{}",
                order.getOrderNo(), context.getOperatorId());
        // 可以在这里添加离开创建状态的业务逻辑
    }
}
