package com.tongxin.smartmall.service.statemachine;

import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.service.UserBehaviorService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * @Title: OrderStateMachine
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.statemachine
 * @Date: 2026/3/5 21:00
 * @Description: 订单状态机
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderStateMachine {

    private Map<OrderStatusConstant.OrderStatusEnum, OrderStateHandler> stateHandlers;
    private final UserBehaviorService userBehaviorService;
    private final OrderItemRepository orderItemRepository;

    @PostConstruct
    public void init() {
        if (this.stateHandlers == null) {
            this.stateHandlers = new EnumMap<>(OrderStatusConstant.OrderStatusEnum.class);
        }
    }

    /**
     * 注册状态处理器
     */
    public void registerHandler(OrderStatusConstant.OrderStatusEnum state, OrderStateHandler handler) {
        stateHandlers.put(state, handler);
    }

    /**
     * 状态转换
     *
     * @param order    订单对象
     * @param targetStatus 目标状态
     * @param context  上下文信息
     */
    public void transition(OrderInfo order, OrderStatusConstant.OrderStatusEnum targetStatus, StateTransitionContext context) {
        // 处理初始状态（null）的情况
        OrderStatusConstant.OrderStatusEnum currentStatus = null;
        Byte orderStatus = order.getOrderStatus();
        if (orderStatus != null) {
            currentStatus = OrderStatusConstant.OrderStatusEnum.getByCode(orderStatus.intValue());
        }

        String currentStatusDesc = currentStatus != null ? currentStatus.getDesc() : "初始状态";
        log.info("订单状态转换开始 | 订单号：{} | 当前状态：{} | 目标状态：{}",
                order.getOrderNo(), currentStatusDesc, targetStatus.getDesc());

        // 验证状态转换是否合法
        validateTransition(currentStatus, targetStatus);

        // 获取当前状态处理器（初始状态可能没有处理器）
        OrderStateHandler currentHandler = stateHandlers.get(currentStatus);
        if (currentHandler != null) {
            // 执行状态转换前置检查
            currentHandler.onExit(order, context);
        }

        // 更新订单状态
        order.setOrderStatus(targetStatus.getCode().byteValue());
        updateOrderTimestamp(order, targetStatus);

        // 记录用户行为得分（根据状态转换记录不同的行为）
        recordUserBehavior(order, currentStatus, targetStatus, context);

        // 执行状态转换后置处理
        OrderStateHandler targetHandler = stateHandlers.get(targetStatus);
        if (targetHandler != null) {
            targetHandler.onEntry(order, context);
        }

        log.info("订单状态转换成功 | 订单号：{} | 新状态：{}", order.getOrderNo(), targetStatus.getDesc());
    }

    /**
     * 获取状态处理器
     */
    public OrderStateHandler getHandler(OrderStatusConstant.OrderStatusEnum state) {
        return stateHandlers.get(state);
    }

    /**
     * 验证状态转换合法性
     */
    private void validateTransition(OrderStatusConstant.OrderStatusEnum current, OrderStatusConstant.OrderStatusEnum target) {
        // 初始状态（从null到创建中）
        if (current == null && target == OrderStatusConstant.OrderStatusEnum.CREATED) {
            return;
        }

        // 定义合法的状态转换
        boolean isValid = switch (current) {
            case CREATED -> target == OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT
                    || target == OrderStatusConstant.OrderStatusEnum.CANCELED;
            case PENDING_PAYMENT -> target == OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY
                    || target == OrderStatusConstant.OrderStatusEnum.CANCELED;
            case PENDING_DELIVERY -> target == OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT
                    || target == OrderStatusConstant.OrderStatusEnum.CANCELED;
            case PENDING_RECEIPT -> target == OrderStatusConstant.OrderStatusEnum.COMPLETED
                    || target == OrderStatusConstant.OrderStatusEnum.REFUNDING;
            case COMPLETED -> target == OrderStatusConstant.OrderStatusEnum.REFUNDING;
            case REFUNDING -> target == OrderStatusConstant.OrderStatusEnum.REFUNDED
                    || target == OrderStatusConstant.OrderStatusEnum.REFUND_FAILED;
            default -> false;
        };

        if (!isValid) {
            throw new BusinessException("INVALID_STATE_TRANSITION",
                    String.format("非法的订单状态转换：%s -> %s", current != null ? current.getDesc() : "初始状态", target.getDesc()));
        }
    }

    /**
     * 更新订单时间戳
     */
    private void updateOrderTimestamp(OrderInfo order, OrderStatusConstant.OrderStatusEnum status) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        switch (status) {
            case PENDING_DELIVERY -> order.setPaidTime(now);
            case PENDING_RECEIPT -> order.setShippedTime(now);
            case COMPLETED -> order.setCompletedTime(now);
            case CANCELED -> order.setCancelTime(now);
        }
        order.setUpdateTime(now);
    }

    /**
     * 记录用户行为得分
     * 根据订单状态转换记录不同的用户行为，用于用户画像构建
     *
     * @param order 订单对象
     * @param currentStatus 当前状态
     * @param targetStatus 目标状态
     * @param context 状态转换上下文
     */
    private void recordUserBehavior(OrderInfo order,
                                     OrderStatusConstant.OrderStatusEnum currentStatus,
                                     OrderStatusConstant.OrderStatusEnum targetStatus,
                                     StateTransitionContext context) {
        try {
            // 获取用户ID
            Long userId = order.getUserId();

            // 根据状态转换记录不同的行为类型
            String behaviorType = determineBehaviorType(currentStatus, targetStatus);

            if (behaviorType != null) {
                // 查询订单中的商品列表
                java.util.List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
                
                if (!orderItems.isEmpty()) {
                    // 为每个商品记录用户行为
                    for (OrderItem orderItem : orderItems) {
                        Long productId = orderItem.getProduct().getId();
                        userBehaviorService.recordBehavior(userId, productId, behaviorType, 0);
                        String currentStatusDesc = currentStatus != null ? currentStatus.getDesc() : "初始状态";
                        log.info("记录用户行为得分 | 用户ID：{} | 商品ID：{} | 行为类型：{} | 状态转换：{} -> {}",
                                userId, productId, behaviorType, currentStatusDesc, targetStatus.getDesc());
                    }
                } else {
                    // 如果订单中没有商品，使用0作为商品ID（兼容处理）
                    userBehaviorService.recordBehavior(userId, 0L, behaviorType, 0);
                    String currentStatusDesc = currentStatus != null ? currentStatus.getDesc() : "初始状态";
                    log.info("记录用户行为得分 | 用户ID：{} | 行为类型：{} | 状态转换：{} -> {} | 订单无商品",
                            userId, behaviorType, currentStatusDesc, targetStatus.getDesc());
                }
            }
        } catch (Exception e) {
            // 记录行为得分失败不影响订单状态转换
            log.error("记录用户行为得分失败 | 订单号：{} | 错误：{}", order.getOrderNo(), e.getMessage(), e);
        }
    }

    /**
     * 根据状态转换确定行为类型
     *
     * @param currentStatus 当前状态
     * @param targetStatus 目标状态
     * @return 行为类型，如果不需要记录则返回null
     */
    private String determineBehaviorType(OrderStatusConstant.OrderStatusEnum currentStatus,
                                          OrderStatusConstant.OrderStatusEnum targetStatus) {
        // 初始状态 -> 创建中：下单行为
        if (currentStatus == null
                && targetStatus == OrderStatusConstant.OrderStatusEnum.CREATED) {
            return "order";
        }

        // 待付款 -> 待发货：支付订单（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT
                && targetStatus == OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY) {
            return "order";
        }

        // 待发货 -> 待收货：发货（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY
                && targetStatus == OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT) {
            return "order";
        }

        // 待收货 -> 已完成：完成订单（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT
                && targetStatus == OrderStatusConstant.OrderStatusEnum.COMPLETED) {
            return "order";
        }

        // 待收货 -> 退款中：申请退款（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT
                && targetStatus == OrderStatusConstant.OrderStatusEnum.REFUNDING) {
            return "order";
        }

        // 已完成 -> 退款中：申请退款（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.COMPLETED
                && targetStatus == OrderStatusConstant.OrderStatusEnum.REFUNDING) {
            return "order";
        }

        // 退款中 -> 已退款：退款完成（下单行为）
        if (currentStatus == OrderStatusConstant.OrderStatusEnum.REFUNDING
                && targetStatus == OrderStatusConstant.OrderStatusEnum.REFUNDED) {
            return "order";
        }

        // 其他状态转换不记录行为
        return null;
    }
}
