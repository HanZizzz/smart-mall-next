package com.tongxin.smartmall.config;

import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.service.statemachine.OrderStateMachine;
import com.tongxin.smartmall.service.statemachine.handler.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * @Title: StateMachineConfig
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.config
 * @Date: 2026/3/5 21:25
 * @Description: 状态机配置类
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
public class StateMachineConfig {

    private final OrderStateMachine orderStateMachine;
    private final CreatedHandler createdHandler;
    private final PendingPaymentHandler pendingPaymentHandler;
    private final PendingDeliveryHandler pendingDeliveryHandler;
    private final PendingReceiptHandler pendingReceiptHandler;
    private final CompletedHandler completedHandler;
    private final CanceledHandler canceledHandler;
    private final RefundingHandler refundingHandler;
    private final RefundedHandler refundedHandler;

    /**
     * 初始化状态机，注册所有状态处理器
     */
    @PostConstruct
    public void init() {
        log.info("开始初始化订单状态机...");

        // 注册各状态处理器
        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.CREATED,
                createdHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT,
                pendingPaymentHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY,
                pendingDeliveryHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT,
                pendingReceiptHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.COMPLETED,
                completedHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.CANCELED,
                canceledHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.REFUNDING,
                refundingHandler
        );

        orderStateMachine.registerHandler(
                OrderStatusConstant.OrderStatusEnum.REFUNDED,
                refundedHandler
        );

        log.info("订单状态机初始化完成，共注册 {} 个状态处理器", 8);
    }
}
