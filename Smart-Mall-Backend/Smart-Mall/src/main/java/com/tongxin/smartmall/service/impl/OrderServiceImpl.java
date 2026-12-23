package com.tongxin.smartmall.service.impl;

import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.Field;
import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.cart.CartCheckoutBo;
import com.tongxin.smartmall.domain.bo.merchant.MerchantOrderDetailBo;
import com.tongxin.smartmall.domain.bo.order.*;
import com.tongxin.smartmall.domain.entity.OrderInfo;
import com.tongxin.smartmall.domain.entity.OrderItem;
import com.tongxin.smartmall.domain.entity.Product;
import com.tongxin.smartmall.domain.entity.ProductSku;
import com.tongxin.smartmall.domain.entity.UserAddress;
import com.tongxin.smartmall.domain.model.TokenSessionModel;
import com.tongxin.smartmall.domain.vo.cart.CartVo;
import com.tongxin.smartmall.domain.vo.order.OrderItemVo;
import com.tongxin.smartmall.domain.vo.order.OrderMerchantQueryVo;
import com.tongxin.smartmall.domain.vo.order.MerchantOrderListVo;
import com.tongxin.smartmall.domain.vo.order.AdminOrderListVo;
import com.tongxin.smartmall.domain.vo.order.AdminOrderExportExcelVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoMapper;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoPageMapper;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.mapper.seckillMapper.SeckillOrderRepository;
import com.tongxin.smartmall.mapper.userMapper.UserAddressRepository;
import com.tongxin.smartmall.common.constants.PaymentConstant;
import com.tongxin.smartmall.service.OrderService;
import com.tongxin.smartmall.service.ProductManagementService;
import com.tongxin.smartmall.service.ProductService;
import com.tongxin.smartmall.service.UserBehaviorService;
import com.tongxin.smartmall.service.payment.MockPaymentService;
import com.tongxin.smartmall.service.coupon.CouponService;
import com.tongxin.smartmall.service.activity.ActivityService;
import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutBo;
import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutResultBo;
import com.tongxin.smartmall.service.product.ProductSkuService;
import com.tongxin.smartmall.service.logistics.LogisticsQueryService;
import com.tongxin.smartmall.service.notification.NotificationService;
import com.tongxin.smartmall.service.cartService.CartService;
import com.tongxin.smartmall.service.statemachine.OrderStateMachine;
import com.tongxin.smartmall.service.statemachine.OrderStateHandler;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import com.tongxin.smartmall.utils.FieldNotNullUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: OrderServiceImpl
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.service.impl
 * @Date: 2026/3/5 21:30
 * @Description: 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderStateMachine orderStateMachine;
    private final OrderInfoRepository orderInfoRepository;
    private final OrderInfoPageMapper orderInfoPageMapper;
    private final OrderItemRepository orderItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final OrderInfoMapper orderInfoMapper;
        private final ProductManagementService productManagementService;
    private final CartService cartService;
    private final UserBehaviorService userBehaviorService;
    private final ProductService productService;
    private final MockPaymentService mockPaymentService;
    private final CouponService couponService;
    private final ActivityService activityService;
    private final ProductSkuService productSkuService;
    private final SeckillOrderRepository seckillOrderRepository;
    private final LogisticsQueryService logisticsQueryService;
    private final NotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrder(Long userId, Long addressId, List<OrderItemBo> orderItems, String remark) {
        log.info("开始创建订单 | 用户ID：{} | 地址ID：{} | 商品数：{}", userId, addressId, orderItems != null ? orderItems.size() : 0);

        // 查询并验证收货地址
        UserAddress address = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ADDRESS_NOT_FOUND,
                        ServiceExMessages.ADDRESS_NOT_FOUND + addressId
                ));

        // 验证地址归属
        if (!address.getUser().getId().equals(userId)) {
            throw new BusinessException(
                    BizErrorCodes.ADDRESS_BELONG_ERROR,
                    "收货地址不属于当前用户"
            );
        }

        // 验证订单商品列表
        if (orderItems == null || orderItems.isEmpty()) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    "订单商品列表不能为空"
            );
        }

        // 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (com.tongxin.smartmall.domain.bo.order.OrderItemBo item : orderItems) {
            totalAmount = totalAmount.add(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
        }

        // 创建订单对象
        OrderInfo order = new OrderInfo();
        order.setOrderNo(generateOrderNo());
        order.setOrderStatus(OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT.getCode().byteValue());
        order.setPaymentMethod((byte) 0); // 未选择支付方式
        order.setPaymentStatus((byte) 0); // 未支付
        order.setTotalAmount(totalAmount);
        order.setActualAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setRemark(remark);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        // 设置用户信息
        order.setUserId(userId);

        // 设置地址信息
        order.setAddressId(address.getId());
        order.setShippingName(address.getRecipient());
        order.setShippingPhone(address.getPhone());
        order.setShippingAddress(address.getProvince() + address.getCity() +
                address.getDistrict() + address.getDetailAddress());

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);

        // 创建订单详情
        List<OrderItem> orderItemList = new ArrayList<>();
        for (com.tongxin.smartmall.domain.bo.order.OrderItemBo item : orderItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            
            // 设置商品信息
            Product product = new Product();
            product.setId(item.getProductId());
            orderItem.setProduct(product);
            orderItem.setProductSku(item.getProductSku());
            
            // 设置其他基本信息
            orderItem.setProductName(item.getProductName());
            orderItem.setProductPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setSubtotal(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
            orderItem.setProductImage(item.getProductImage());
            orderItem.setCreateTime(LocalDateTime.now());
            orderItemList.add(orderItem);
        }
        orderItemRepository.saveAll(orderItemList);

        // 触发状态机（进入待付款状态）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(userId)
                .operatorType("user")
                .remark(remark)
                .build();

        orderStateMachine.transition(savedOrder,
                OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT, context);

        // 再次保存（状态机可能修改了订单）
        savedOrder = orderInfoRepository.save(savedOrder);

        log.info("订单创建成功 | 订单号：{} | 订单ID：{} | 商品数：{}", savedOrder.getOrderNo(), savedOrder.getId(), orderItemList.size());
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrderFromCart(Long userId, Long addressId, List<Long> cartIds, String remark,
                                         Long userCouponId, Long activityId, String groupNo) {
        log.info("开始从购物车创建订单 | 用户ID：{} | 地址ID：{} | 购物车商品数：{} | userCouponId：{} | activityId：{}",
                userId, addressId, cartIds.size(), userCouponId, activityId);

        // 验证购物车商品ID列表
        if (cartIds == null || cartIds.isEmpty()) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    "购物车商品ID列表不能为空"
            );
        }

        // 查询并验证收货地址
        UserAddress address = userAddressRepository.findById(addressId)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ADDRESS_NOT_FOUND,
                        ServiceExMessages.ADDRESS_NOT_FOUND + addressId
                ));

        // 验证地址归属
        if (!address.getUser().getId().equals(userId)) {
            throw new BusinessException(
                    BizErrorCodes.ADDRESS_BELONG_ERROR,
                    "收货地址不属于当前用户"
            );
        }

        // 查询购物车商品
        List<CartVo> cartItems = cartService.getCartItemsByIds(cartIds);
        if (cartItems.isEmpty()) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    "购物车商品不存在或已被删除"
            );
        }

        // 验证购物车商品归属
        for (CartVo cartItem : cartItems) {
            if (!cartItem.getUserId().equals(userId)) {
                throw new BusinessException(
                        BizErrorCodes.PARAM_ERROR,
                        "购物车商品不属于当前用户"
                );
            }
        }

        for (CartVo cartItem : cartItems) {
            // 紧急兼容：先通过 SKU 服务统一解析历史购物车里的旧 productSku，再回写真实 skuCode，避免订单明细/支付扣库存继续使用 pro 等占位值。
            ProductSku resolvedSku = productSkuService.requireEnabledSku(cartItem.getProductId(), cartItem.getProductSku());
            if (resolvedSku != null) {
                cartItem.setProductSku(resolvedSku.getSkuCode());
                cartItem.setPrice(resolvedSku.getPrice());
                if (resolvedSku.getImage() != null && !resolvedSku.getImage().isBlank()) {
                    cartItem.setProductImage(resolvedSku.getImage());
                }
            } else {
                cartItem.setProductSku(null);
            }
            productSkuService.validateStock(cartItem.getProductId(), cartItem.getProductSku(), cartItem.getQuantity());
        }

        // 创建订单对象（初始状态为null，通过状态机设置）
        OrderInfo order = new OrderInfo();
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        // 不设置orderStatus，让状态机来设置初始状态
        order.setPaymentMethod((byte) 0); // 未选择支付方式
        order.setPaymentStatus((byte) 0); // 未支付
        order.setRemark(remark);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        // 设置用户信息
        order.setUserId(userId);

        // 设置地址信息
        order.setAddressId(address.getId());
        order.setShippingName(address.getRecipient());
        order.setShippingPhone(address.getPhone());
        order.setShippingAddress(address.getProvince() + address.getCity() +
                address.getDistrict() + address.getDetailAddress());

        ActivityCheckoutBo activityCheckoutBo = new ActivityCheckoutBo();
        activityCheckoutBo.setUserId(userId);
        activityCheckoutBo.setCartItems(cartItems);
        activityCheckoutBo.setActivityId(activityId);
        activityCheckoutBo.setGroupNo(groupNo);
        activityCheckoutBo.setOrderNo(orderNo);
        ActivityCheckoutResultBo activityResult = activityService.applyOnCheckout(activityCheckoutBo);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartVo cartItem : cartItems) {
            BigDecimal unitPrice = activityResult.getCartUnitPrices()
                    .getOrDefault(cartItem.getId(), cartItem.getPrice());
            totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalAmount(totalAmount);
        BigDecimal activityDiscount = activityResult.getActivityDiscount() != null
                ? activityResult.getActivityDiscount() : BigDecimal.ZERO;
        BigDecimal amountAfterActivity = totalAmount.subtract(activityDiscount).max(BigDecimal.ZERO);
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (userCouponId != null) {
            couponDiscount = couponService.applyUserCouponOnOrder(userId, userCouponId, amountAfterActivity, orderNo);
        }
        BigDecimal totalDiscount = activityDiscount.add(couponDiscount);
        order.setDiscountAmount(totalDiscount);
        order.setActualAmount(totalAmount.subtract(totalDiscount).max(BigDecimal.ZERO));
        order.setActivityId(activityResult.getActivityId() != null ? activityResult.getActivityId() : activityId);
        order.setActivityGroupNo(activityResult.getGroupNo() != null ? activityResult.getGroupNo() : groupNo);

        // 保存订单
        log.info("保存订单前 | 订单号：{} | 优惠：{}", order.getOrderNo(), totalDiscount);
        OrderInfo savedOrder = orderInfoRepository.save(order);
        log.info("保存订单后 | 订单号：{}", savedOrder.getOrderNo());

        // 创建订单详情
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartVo cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            
            // 设置商品信息
            Product product = new Product();
            product.setId(cartItem.getProductId());
            orderItem.setProduct(product);
            orderItem.setProductSku(cartItem.getProductSku());
            
            // 设置其他基本信息
            BigDecimal unitPrice = activityResult.getCartUnitPrices()
                    .getOrDefault(cartItem.getId(), cartItem.getPrice());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductPrice(unitPrice);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            orderItem.setProductImage(cartItem.getProductImage());
            orderItem.setCreateTime(LocalDateTime.now());
            orderItems.add(orderItem);
        }
        orderItemRepository.saveAll(orderItems);

        // 清空购物车中已下单的商品
        cartService.removeCartItems(cartIds);

        // 触发状态机（先进入创建状态）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(userId)
                .operatorType("user")
                .remark(remark)
                .build();

        orderStateMachine.transition(savedOrder,
                OrderStatusConstant.OrderStatusEnum.CREATED, context);

        // 从创建状态转换到待付款状态
        orderStateMachine.transition(savedOrder,
                OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT, context);

        // 再次保存（状态机可能修改了订单）
        log.info("状态转换后保存前 | 订单号：{}", savedOrder.getOrderNo());
        savedOrder = orderInfoRepository.save(savedOrder);
        log.info("状态转换后保存后 | 订单号：{}", savedOrder.getOrderNo());

        log.info("从购物车创建订单成功 | 订单号：{} | 订单ID：{} | 商品数：{}",
                savedOrder.getOrderNo(), savedOrder.getId(), orderItems.size());
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrderFromCart(CartCheckoutBo cartCheckoutBo) {
        log.info("开始从购物车创建订单(BO版本) | 用户ID：{} | 地址ID：{} | 购物车商品数：{} | IP：{}",
                cartCheckoutBo.getUserId(), cartCheckoutBo.getAddressId(),
                cartCheckoutBo.getCartIds().size(), cartCheckoutBo.getIp());

        // 调用原有的实现方法
        OrderInfo savedOrder = createOrderFromCart(
                cartCheckoutBo.getUserId(),
                cartCheckoutBo.getAddressId(),
                cartCheckoutBo.getCartIds(),
                cartCheckoutBo.getRemark(),
                cartCheckoutBo.getUserCouponId(),
                cartCheckoutBo.getActivityId(),
                cartCheckoutBo.getGroupNo()
        );

        log.info("从购物车创建订单成功(BO版本) | 订单号：{} | 订单ID：{} | 用户ID：{}",
                savedOrder.getOrderNo(), savedOrder.getId(), cartCheckoutBo.getUserId());
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo payOrder(String orderNo, Integer paymentMethod, Long operatorId) {
        log.info("开始支付订单 | 订单号：{} | 支付方式：{}", orderNo, paymentMethod);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法支付"
            );
        }

        // 更新支付信息
        order.setPaymentMethod(paymentMethod.byteValue());
        order.setPaymentStatus((byte) 1); // 已支付
        order.setPaidTime(LocalDateTime.now());

        // 触发状态机（待付款 -> 待发货）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("user")
                .remark("用户支付")
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);
        deductSkuStockForOrder(savedOrder.getId());
        onActivityOrderPaid(savedOrder);
        mockPaymentService.recordMockSuccess(savedOrder, paymentMethod.byteValue(), operatorId);

        log.info("订单支付成功（模拟） | 订单号：{}", orderNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo payOrder(OrderPayBo orderPayBo) {
        log.info("开始支付订单 | 订单号：{} | 支付方式：{} | IP：{}", 
                orderPayBo.getOrderNo(), orderPayBo.getPaymentMethod(), orderPayBo.getIp());

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderPayBo.getOrderNo())
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderPayBo.getOrderNo()
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法支付"
            );
        }

        // 更新支付信息
        order.setPaymentMethod(orderPayBo.getPaymentMethod().byteValue());
        order.setPaymentStatus((byte) 1); // 已支付
        order.setPaidTime(LocalDateTime.now());

        // 触发状态机（待付款 -> 待发货）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(orderPayBo.getOperatorId())
                .operatorType("user")
                .remark("用户支付")
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);
        deductSkuStockForOrder(savedOrder.getId());
        onActivityOrderPaid(savedOrder);
        byte channel = orderPayBo.getPaymentMethod() != null
                ? orderPayBo.getPaymentMethod().byteValue()
                : PaymentConstant.Channel.NONE;
        mockPaymentService.recordMockSuccess(savedOrder, channel, orderPayBo.getOperatorId());
        notificationService.notifyOrderEvent(savedOrder.getUserId(), savedOrder.getOrderNo(),
                "支付成功", "您的订单已支付，订单号：" + savedOrder.getOrderNo());

        log.info("订单支付成功（模拟） | 订单号：{}", orderPayBo.getOrderNo());
        return savedOrder;
    }

    private void onActivityOrderPaid(OrderInfo order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        boolean flashReserved = seckillOrderRepository.findByOrderNo(order.getOrderNo()).isPresent();
        activityService.onOrderPaid(order.getActivityId(), order.getActivityGroupNo(), items, flashReserved);
        seckillOrderRepository.findByOrderNo(order.getOrderNo()).ifPresent(so -> {
            so.setStatus((byte) 1);
            seckillOrderRepository.save(so);
        });
    }

    private void deductSkuStockForOrder(Long orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        for (OrderItem item : items) {
            if (item.getProduct() == null || item.getProduct().getId() == null) {
                continue;
            }
            productSkuService.deductStock(item.getProduct().getId(), item.getProductSku(), item.getQuantity());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo shipOrder(String orderNo, String trackingNo, Long operatorId) {
        log.info("开始发货订单 | 订单号：{} | 物流单号：{}", orderNo, trackingNo);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.PENDING_DELIVERY.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法发货"
            );
        }

        // 触发状态机（待发货 -> 待收货）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("merchant")
                .trackingNo(trackingNo)
                .remark("商家发货")
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT, context);

        order.setTrackingNo(trackingNo);
        order.setShippedTime(LocalDateTime.now());

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);
        logisticsQueryService.ensureForShipment(orderNo, trackingNo);
        if (savedOrder.getUserId() != null) {
            notificationService.notifyOrderEvent(savedOrder.getUserId(), orderNo,
                    "订单已发货", "您的订单已发货，运单号：" + trackingNo);
        }

        log.info("订单发货成功 | 订单号：{} | 物流单号：{}", orderNo, trackingNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo confirmReceipt(String orderNo, Long operatorId) {
        log.info("开始确认收货 | 订单号：{}", orderNo);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法确认收货"
            );
        }

        // 触发状态机（待收货 -> 已完成）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("user")
                .remark("用户确认收货")
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.COMPLETED, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);

        // 增加商品销量
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : orderItems) {
            // 增加商品销量，并在product_sales表中添加记录
            productService.increaseSales(item.getProduct().getId(), item.getQuantity(), order.getId());
        }

        // 记录用户行为
        try {
            for (OrderItem item : orderItems) {
                userBehaviorService.recordBehavior(operatorId, item.getProduct().getId(), "order", 0);
                log.info("记录用户确认收货行为 | 用户ID：{} | 商品ID：{} | 订单号：{}", operatorId, item.getProduct().getId(), orderNo);
            }
        } catch (Exception e) {
            // 记录行为失败不影响订单状态转换
            log.error("记录用户行为失败 | 订单号：{} | 错误：{}", orderNo, e.getMessage(), e);
        }

        log.info("确认收货成功 | 订单号：{}", orderNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo cancelOrder(String orderNo, Long operatorId, String reason) {
        log.info("开始取消订单 | 订单号：{} | 原因：{}", orderNo, reason);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 获取当前状态处理器并验证是否允许取消
        OrderStatusConstant.OrderStatusEnum currentStatus =
                OrderStatusConstant.OrderStatusEnum.getByCode(order.getOrderStatus().intValue());
        OrderStateHandler handler = orderStateMachine.getHandler(currentStatus);

        if (handler == null || !handler.canCancel(order)) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "当前订单状态不允许取消"
            );
        }

        // 触发状态机（当前状态 -> 已取消）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("user")
                .remark(reason)
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.CANCELED, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);

        log.info("订单取消成功 | 订单号：{}", orderNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo applyRefund(String orderNo, Long operatorId, BigDecimal refundAmount, String reason) {
        log.info("开始申请退款 | 订单号：{} | 退款金额：{}", orderNo, refundAmount);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 获取当前状态处理器并验证是否允许退款
        OrderStatusConstant.OrderStatusEnum currentStatus =
                OrderStatusConstant.OrderStatusEnum.getByCode(order.getOrderStatus().intValue());
        OrderStateHandler handler = orderStateMachine.getHandler(currentStatus);

        if (handler == null || !handler.canRefund(order)) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "当前订单状态不允许退款"
            );
        }

        // 触发状态机（当前状态 -> 退款中）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("user")
                .refundAmount(refundAmount)
                .refundReason(reason)
                .remark("用户申请退款")
                .build();

        orderStateMachine.transition(order,
                OrderStatusConstant.OrderStatusEnum.REFUNDING, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);

        log.info("退款申请成功 | 订单号：{}", orderNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo processRefund(String orderNo, Long operatorId, boolean approved) {
        log.info("开始处理退款 | 订单号：{} | 是否同意：{}", orderNo, approved);

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + orderNo
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.REFUNDING.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法处理退款"
            );
        }

        // 触发状态机（退款中 -> 已退款/退款失败）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(operatorId)
                .operatorType("merchant")
                .remark(approved ? "商家同意退款" : "商家拒绝退款")
                .build();

        OrderStatusConstant.OrderStatusEnum targetStatus = approved
                ? OrderStatusConstant.OrderStatusEnum.REFUNDED
                : OrderStatusConstant.OrderStatusEnum.REFUND_FAILED;

        orderStateMachine.transition(order, targetStatus, context);

        // 保存订单
        OrderInfo savedOrder = orderInfoRepository.save(order);

        log.info("退款审核成功 | 订单号：{}", orderNo);
        return savedOrder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void userConfirmReceipt(UserConfirmReceiptBo bo) {
        log.info("开始用户确认收货 | 订单号：{} | 用户ID：{}", bo.getOrderNo(), bo.getUserId());

        // 查询订单
        OrderInfo order = orderInfoRepository.findByOrderNo(bo.getOrderNo())
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.ORDER_NOT_FOUND,
                        "订单不存在：" + bo.getOrderNo()
                ));

        // 验证订单状态
        if (!order.getOrderStatus().equals(
                OrderStatusConstant.OrderStatusEnum.PENDING_RECEIPT.getCode().byteValue())) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_STATUS_ERROR,
                    "订单状态不正确，无法确认收货"
            );
        }

        // 触发状态机（待收货 -> 已完成）
        StateTransitionContext context = StateTransitionContext.builder()
                .operatorId(bo.getUserId())
                .operatorType("user")
                .remark("用户确认收货")
                .build();

        orderStateMachine.transition(order, OrderStatusConstant.OrderStatusEnum.COMPLETED, context);

        // 保存订单
        orderInfoRepository.save(order);

        // 增加商品销量
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : orderItems) {
            // 增加商品销量，并在product_sales表中添加记录
            productService.increaseSales(item.getProduct().getId(), item.getQuantity(), order.getId());
        }

        // 记录用户行为
        try {
            Long userId = bo.getUserId();
            for (OrderItem item : orderItems) {
                userBehaviorService.recordBehavior(userId, item.getProduct().getId(), "order", 0);
                log.info("记录用户确认收货行为 | 用户ID：{} | 商品ID：{} | 订单号：{}", userId, item.getProduct().getId(), bo.getOrderNo());
            }
        } catch (Exception e) {
            // 记录行为失败不影响订单状态转换
            log.error("记录用户行为失败 | 订单号：{} | 错误：{}", bo.getOrderNo(), e.getMessage(), e);
        }

        log.info("用户确认收货成功 | 订单号：{}", bo.getOrderNo());
    }

    // 商家查询指定商品订单（需该商品权限）
    @Override
    public OrderMerchantQueryVo merchantQuery(OrderMerchantQueryBo bo) {
        // 校验参数，查询参数列表中至少有一个查询条件
        // 过滤空字段
//        Map<String, Object> notNullFields = FieldNotNullUtil.filterNullFields(bo);
        // 校验当前用户是否是商家用户，并是否有该商品权限
//        orderInfoRepository.findByOrderNo()

        // 根据订单号查询出指定订单下的商品
        OrderInfo orderInfo = orderInfoMapper.findByOrderNo(bo.getOrderNo());
        // 根据指定订单查询订单详情
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderInfo.getId());
        // 过滤出指定的商品详情
        OrderItem orderItem = orderItems.stream()
                .filter(item ->
                        item.getProduct() != null           // 防product空指针
                                && item.getProduct().getId() != null // 防id空指针
                                && item.getProduct().getId().equals(bo.getProductId())
                )
                .findFirst()
                .orElse(null);

        // 转换vo对象，返回
        OrderMerchantQueryVo vo = new OrderMerchantQueryVo(
                orderInfo.getId(),
                orderItem.getId(),
                bo.getProductId(),
                orderItem.getProductSku(),
                orderItem.getProductName(),
                orderItem.getProductPrice(),
                orderItem.getQuantity(),
                orderItem.getSubtotal(),
                orderItem.getProductImage(),
                orderItem.getOrder().getOrderNo(),
                bo.getUserId(),
                orderItem.getOrder().getPaymentMethod(),
                orderItem.getOrder().getPaymentStatus(),
                orderItem.getOrder().getOrderStatus(),
                orderInfo.getShippingAddress(),
                orderInfo.getShippingPhone(),
                orderInfo.getShippingName(),
                orderInfo.getTrackingNo(),
                orderInfo.getRemark(),
                orderInfo.getCreateTime(),
                orderInfo.getUpdateTime(),
                orderInfo.getPaidTime(),
                orderInfo.getShippedTime(),
                orderInfo.getCompletedTime(),
                orderInfo.getCancelTime()
        );

        return vo;
    }

    @Override
    public OrderMerchantQueryVo getMerchantOrderDetail(MerchantOrderDetailBo bo) {
        if (bo == null || bo.getUserId() == null || bo.getProductId() == null || bo.getOrderNo() == null || bo.getOrderNo().isBlank()) {
            throw new BusinessException(
                    BizErrorCodes.PARAM_ERROR,
                    ServiceExMessages.PARAM_ERROR
            );
        }

        boolean hasPermission = productManagementService.checkProductManagementPermission(bo.getUserId(), bo.getProductId(), 1);
        if (!hasPermission) {
            throw new BusinessException(
                    BizErrorCodes.PRODUCT_PERMISSION_DENIED,
                    ServiceExMessages.PRODUCT_PERMISSION_DENIED
            );
        }

        OrderInfo orderInfo = orderInfoMapper.findByOrderNo(bo.getOrderNo());
        if (orderInfo == null) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_NOT_FOUND,
                    ServiceExMessages.ORDER_NOT_FOUND + bo.getOrderNo()
            );
        }

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderInfo.getId());
        if (orderItems == null || orderItems.isEmpty()) {
            throw new BusinessException(
                    BizErrorCodes.ORDER_NOT_FOUND,
                    ServiceExMessages.ORDER_NOT_FOUND + bo.getOrderNo()
            );
        }

        OrderItem targetOrderItem = orderItems.stream()
                .filter(item -> item.getProduct() != null && item.getProduct().getId() != null)
                .filter(item -> item.getProduct().getId().equals(bo.getProductId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        BizErrorCodes.PRODUCT_PERMISSION_DENIED,
                        ServiceExMessages.PRODUCT_PERMISSION_DENIED
                ));

        return new OrderMerchantQueryVo(
                orderInfo.getId(),
                targetOrderItem.getId(),
                bo.getProductId(),
                targetOrderItem.getProductSku(),
                targetOrderItem.getProductName(),
                targetOrderItem.getProductPrice(),
                targetOrderItem.getQuantity(),
                targetOrderItem.getSubtotal(),
                targetOrderItem.getProductImage(),
                orderInfo.getOrderNo(),
                orderInfo.getUserId(),
                orderInfo.getPaymentMethod(),
                orderInfo.getPaymentStatus(),
                orderInfo.getOrderStatus(),
                orderInfo.getShippingAddress(),
                orderInfo.getShippingPhone(),
                orderInfo.getShippingName(),
                orderInfo.getTrackingNo(),
                orderInfo.getRemark(),
                orderInfo.getCreateTime(),
                orderInfo.getUpdateTime(),
                orderInfo.getPaidTime(),
                orderInfo.getShippedTime(),
                orderInfo.getCompletedTime(),
                orderInfo.getCancelTime()
        );
    }

    /**
     * 生成订单号（雪花算法或UUID）
     */
    private String generateOrderNo() {
        // TODO: 使用雪花算法生成唯一订单号
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public IPage<OrderInfo> getUserOrderList(com.tongxin.smartmall.domain.bo.order.OrderQueryBo bo) {
        log.info("查询用户订单列表 | 用户ID：{} | 状态：{} | 页码：{} | 每页大小：{}", 
                bo.getUserId(), bo.getStatus(), bo.getPageNum(), bo.getPageSize());

        // 创建分页对象
        Page<OrderInfo> page = new Page<>(bo.getPageNum(), bo.getPageSize());

        // 构建查询条件
        QueryWrapper<OrderInfo> queryWrapper = new QueryWrapper<>();
        // 使用数据库字段名查询用户ID
        queryWrapper.eq("user_id", bo.getUserId());
        
        // 如果指定了状态，添加状态条件
        if (bo.getStatus() != null) {
            queryWrapper.eq("order_status", bo.getStatus());
        }

        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");

        // 执行分页查询
        return orderInfoPageMapper.selectPage(page, queryWrapper);
    }

    @Override
    public List<OrderItemVo> getOrderDetails(String orderNo, TokenSessionModel tokenSession) {
        // 如果该订单号不是该用户的，则返回空
        Long userId = tokenSession.getUserId();
        OrderInfo orderInfo = orderInfoMapper.findByOrderNo(orderNo);
//        log.info("订单信息：{}", orderInfo);
        if (Objects.isNull(orderInfo)){
            return Collections.emptyList();
        }
        if (!orderInfo.getUserId().equals(userId)){
            return Collections.emptyList();
        }

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderInfo.getId());

        return orderItems.stream().map(this::convertToVo).toList();
    }

    private OrderItemVo convertToVo(OrderItem item) {
        OrderItemVo vo = new OrderItemVo();
        vo.setId(item.getId());
        vo.setProductSku(item.getProductSku());
        vo.setProductName(item.getProductName());
        vo.setPrice(item.getProductPrice());
        vo.setQuantity(item.getQuantity());
        vo.setSubtotal(item.getSubtotal());
        vo.setProductImage(item.getProductImage());
        vo.setCreateTime(item.getCreateTime());
        return vo;
    }

    @Override
    public List<MerchantOrderListVo> merchantOrderList(MerchantOrderListBo bo) {
//        log.info("商家查询订单列表 | 商家ID：{} | 商品ID列表：{} | 订单号列表：{} | 订单状态：{}",
//                bo.getMerchantId(), bo.getProductId(), bo.getOrderNo(), bo.getOrderStatus());
//
//        // 查询该商家有权限管理的商品ID列表
        List<Long> productIds = orderInfoMapper.findProductIdsByMerchantId(bo.getMerchantId());
//        log.info("商品列表：{}", productIds);
//
        if (productIds.isEmpty()) {
            // 没有可管理的商品，返回空结果
            return Collections.emptyList();
        }
//
//        // 构建查询条件
//        // 如果BO中指定了商品ID列表，取交集
        if (bo.getProductId() != null && !bo.getProductId().isEmpty()) {
            productIds.retainAll(bo.getProductId());
            if (productIds.isEmpty()) {
                return Collections.emptyList();
            }
        }
        log.info("商品列表：{}", productIds);

        // 查询订单商品关联表，找到包含这些商品的订单
        List<Map<String, Object>> orderItemsWithOrderId = orderInfoMapper.findOrderItemsByProductIdsWithOrderId(productIds);

        if (orderItemsWithOrderId.isEmpty()) {
            return Collections.emptyList();
        }
        log.info("订单列表：{}", orderItemsWithOrderId);

        // 提取订单ID列表
        List<Long> orderIds = orderItemsWithOrderId.stream()
                .map(orderItemMap -> (Long) orderItemMap.get("order_id"))
                .distinct()
                .toList();

        // 查询订单主表信息
        List<OrderInfo> orderInfos = new ArrayList<>();
        if (!orderIds.isEmpty()) {
            orderInfos = orderInfoMapper.findOrderInfosByIds(orderIds);
        }

        // 应用多条件筛选
        if (bo.getOrderNo() != null && !bo.getOrderNo().isEmpty()) {
            orderInfos = orderInfos.stream()
                    .filter(order -> bo.getOrderNo().contains(order.getOrderNo()))
                    .collect(Collectors.toList());
        }

        if (bo.getOrderStatus() != null) {
            orderInfos = orderInfos.stream()
                    .filter(order -> order.getOrderStatus().equals(bo.getOrderStatus()))
                    .collect(Collectors.toList());
        }

        if (bo.getPaidTime() != null) {
            orderInfos = orderInfos.stream()
                    .filter(order -> order.getPaidTime() != null && order.getPaidTime().isAfter(bo.getPaidTime()))
                    .collect(Collectors.toList());
        }

        if (bo.getShippedTime() != null) {
            orderInfos = orderInfos.stream()
                    .filter(order -> order.getShippedTime() != null && order.getShippedTime().isAfter(bo.getShippedTime()))
                    .collect(Collectors.toList());
        }

        if (bo.getCompletedTime() != null) {
            orderInfos = orderInfos.stream()
                    .filter(order -> order.getCompletedTime() != null && order.getCompletedTime().isAfter(bo.getCompletedTime()))
                    .collect(Collectors.toList());
        }

        if (bo.getCancelTime() != null) {
            orderInfos = orderInfos.stream()
                    .filter(order -> order.getCancelTime() != null && order.getCancelTime().isAfter(bo.getCancelTime()))
                    .collect(Collectors.toList());
        }

//        log.info("订单列表：{}", orderItems);

        // 转换为VO并返回
        List<MerchantOrderListVo> voList = new ArrayList<>();

        // 为每个订单商品创建VO对象
        for (Map<String, Object> orderItemMap : orderItemsWithOrderId) {
            // 从Map中获取order_id
            Long orderId = (Long) orderItemMap.get("order_id");
//            Long orderId = (Long) orderItemMap.get();
            if (orderId == null) {
                continue;
            }

            // 找到对应的订单信息
            OrderInfo orderInfo = orderInfos.stream()
                    .filter(o -> o.getId().equals(orderId))
                    .findFirst()
                    .orElse(null);

            if (orderInfo != null) {
                MerchantOrderListVo vo = new MerchantOrderListVo();
                vo.setOrderInfoId(orderInfo.getId());
                vo.setOrderItemId((Long) orderItemMap.get("id"));
                vo.setProductId(orderItemMap.get("product_id") != null ? Long.parseLong(orderItemMap.get("product_id").toString()) : null);
                vo.setProductSku(orderItemMap.get("product_sku") != null ? orderItemMap.get("product_sku").toString() : null);
                vo.setProductName(orderItemMap.get("product_name") != null ? orderItemMap.get("product_name").toString() : null);
                vo.setProductPrice(orderItemMap.get("product_price") != null ? new BigDecimal(orderItemMap.get("product_price").toString()) : null);
                vo.setQuantity(orderItemMap.get("quantity") != null ? Integer.parseInt(orderItemMap.get("quantity").toString()) : null);
                vo.setSubtotal(orderItemMap.get("subtotal") != null ? new BigDecimal(orderItemMap.get("subtotal").toString()) : null);
                vo.setProductImage(orderItemMap.get("product_image") != null ? orderItemMap.get("product_image").toString() : null);
                vo.setOrderNo(orderInfo.getOrderNo());
                vo.setUserId(orderInfo.getUserId());
                vo.setPaymentMethod(orderInfo.getPaymentMethod());
                vo.setPaymentStatus(orderInfo.getPaymentStatus());
                vo.setOrderStatus(orderInfo.getOrderStatus());
                vo.setShippingAddress(orderInfo.getShippingAddress());
                vo.setShippingPhone(orderInfo.getShippingPhone());
                vo.setShippingName(orderInfo.getShippingName());
                vo.setTrackingNo(orderInfo.getTrackingNo());
                vo.setRemark(orderInfo.getRemark());
                vo.setCreateTime(orderInfo.getCreateTime());
                vo.setUpdateTime(orderInfo.getUpdateTime());
                vo.setPaidTime(orderInfo.getPaidTime());
                vo.setShippedTime(orderInfo.getShippedTime());
                vo.setCompletedTime(orderInfo.getCompletedTime());
                vo.setCancelTime(orderInfo.getCancelTime());

                voList.add(vo);
            }
        }

        // 实现分页
        if (bo.getPageNum() != null && bo.getPageSize() != null) {
            int startIndex = (bo.getPageNum() - 1) * bo.getPageSize();
            int endIndex = Math.min(startIndex + bo.getPageSize(), voList.size());

            if (startIndex < voList.size()) {
                voList = voList.subList(startIndex, endIndex);
            } else {
                voList = Collections.emptyList();
            }
        }

        // 返回VO列表
        return voList;
//        return Collections.emptyList();
    }

    @Override
    public IPage<AdminOrderListVo> adminOrderList(AdminOrderListBo bo) {
        log.info("管理员查询订单列表 | 商品ID列表：{} | 订单号列表：{} | 订单状态：{}",
                bo.getProductId(), bo.getOrderNo(), bo.getOrderStatus());

        // 构建分页对象
        Page<OrderInfo> page = new Page<>(bo.getPageNum(), bo.getPageSize());

        // 构建查询条件
        QueryWrapper<OrderInfo> queryWrapper = new QueryWrapper<>();
        
        // 订单号筛选
        if (bo.getOrderNo() != null && !bo.getOrderNo().isEmpty()) {
            queryWrapper.in("order_no", bo.getOrderNo());
        }

        // 订单状态筛选
        if (bo.getOrderStatus() != null) {
            queryWrapper.eq("order_status", bo.getOrderStatus());
        }

        // 支付时间筛选
        if (bo.getPaidTime() != null) {
            queryWrapper.ge("paid_time", bo.getPaidTime());
        }

        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");

        // 执行分页查询
        IPage<OrderInfo> orderInfoPage = orderInfoMapper.selectPage(page, queryWrapper);

        // 如果指定了商品ID筛选，需要额外处理
        if (bo.getProductId() != null && !bo.getProductId().isEmpty()) {
            // 查询包含指定商品的订单ID
            List<Long> orderIdsWithProducts = orderInfoMapper.findOrderIdsByProductIds(bo.getProductId());
            
            // 过滤出包含指定商品的订单
            List<OrderInfo> filteredOrders = orderInfoPage.getRecords().stream()
                    .filter(order -> orderIdsWithProducts.contains(order.getId()))
                    .collect(Collectors.toList());

            // 重新计算分页信息
            int total = filteredOrders.size();
            int startIndex = (bo.getPageNum() - 1) * bo.getPageSize();
            int endIndex = Math.min(startIndex + bo.getPageSize(), total);

            List<OrderInfo> pagedOrders;
            if (startIndex < total) {
                pagedOrders = filteredOrders.subList(startIndex, endIndex);
            } else {
                pagedOrders = Collections.emptyList();
            }

            // 转换为VO列表
            List<AdminOrderListVo> voList = pagedOrders.stream()
                    .map(this::convertToAdminOrderListVo)
                    .collect(Collectors.toList());

            // 创建分页结果
            Page<AdminOrderListVo> voPage = new Page<>(bo.getPageNum(), bo.getPageSize(), total);
            voPage.setRecords(voList);
            return voPage;
        }

        // 转换为VO列表
        List<AdminOrderListVo> voList = orderInfoPage.getRecords().stream()
                .map(this::convertToAdminOrderListVo)
                .collect(Collectors.toList());

        // 创建分页结果
        Page<AdminOrderListVo> voPage = new Page<>(bo.getPageNum(), bo.getPageSize(), orderInfoPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

        @Override
        public List<AdminOrderListVo> exportAdminOrderList(AdminOrderExportBo bo) {
                if (bo == null) {
                        return Collections.emptyList();
                }

                String orderNo = bo.getOrderNo() == null ? null : bo.getOrderNo().trim();
                List<Long> productIds = bo.getProductId() == null
                                ? Collections.emptyList()
                                : bo.getProductId().stream()
                                .filter(Objects::nonNull)
                                .distinct()
                                .collect(Collectors.toList());

                log.info("管理员导出订单 | 订单号：{} | 用户ID：{} | 订单状态：{} | 支付状态：{} | 支付时间：{}~{} | 创建时间：{}~{}",
                                orderNo, bo.getUserId(), bo.getOrderStatus(), bo.getPayStatus(),
                                bo.getPaidTimeStart(), bo.getPaidTimeEnd(), bo.getCreateTimeStart(), bo.getCreateTimeEnd());

                QueryWrapper<OrderInfo> queryWrapper = new QueryWrapper<>();

                if (orderNo != null && !orderNo.isBlank()) {
                        queryWrapper.like("order_no", orderNo);
                }
                if (bo.getUserId() != null) {
                        queryWrapper.eq("user_id", bo.getUserId());
                }
                if (bo.getOrderStatus() != null) {
                        queryWrapper.eq("order_status", bo.getOrderStatus());
                }
                if (bo.getPayStatus() != null) {
                        queryWrapper.eq("payment_status", bo.getPayStatus());
                }
                if (bo.getPaidTimeStart() != null) {
                        queryWrapper.ge("paid_time", bo.getPaidTimeStart());
                }
                if (bo.getPaidTimeEnd() != null) {
                        queryWrapper.le("paid_time", bo.getPaidTimeEnd());
                }
                if (bo.getCreateTimeStart() != null) {
                        queryWrapper.ge("create_time", bo.getCreateTimeStart());
                }
                if (bo.getCreateTimeEnd() != null) {
                        queryWrapper.le("create_time", bo.getCreateTimeEnd());
                }

                if (!productIds.isEmpty()) {
                        List<Long> orderIdsWithProducts = orderInfoMapper.findOrderIdsByProductIds(productIds);
                        if (orderIdsWithProducts == null || orderIdsWithProducts.isEmpty()) {
                                return Collections.emptyList();
                        }
                        queryWrapper.in("id", orderIdsWithProducts);
                }

                queryWrapper.orderByDesc("create_time");

                List<OrderInfo> orders = orderInfoMapper.selectList(queryWrapper);
                return orders.stream().map(this::convertToAdminOrderListVo).collect(Collectors.toList());
        }

        @Override
        public List<AdminOrderExportExcelVo> exportAdminOrderExcelList(AdminOrderExportBo bo) {
                List<AdminOrderListVo> orderList = exportAdminOrderList(bo);
                return orderList.stream().map(this::convertToAdminOrderExportExcelVo).collect(Collectors.toList());
        }

    private AdminOrderListVo convertToAdminOrderListVo(OrderInfo orderInfo) {
        AdminOrderListVo vo = new AdminOrderListVo();
        vo.setId(orderInfo.getId());
        vo.setOrderNo(orderInfo.getOrderNo());
        vo.setUserId(orderInfo.getUserId());
        vo.setTotalAmount(orderInfo.getTotalAmount());
        vo.setOrderStatus(orderInfo.getOrderStatus());
        vo.setPayStatus(orderInfo.getPaymentStatus());
        vo.setPaidTime(orderInfo.getPaidTime());
        vo.setCreateTime(orderInfo.getCreateTime());
        vo.setUpdateTime(orderInfo.getUpdateTime());
        vo.setShippingAddress(orderInfo.getShippingAddress());
        vo.setReceiverName(orderInfo.getShippingName());
        vo.setReceiverPhone(orderInfo.getShippingPhone());
        return vo;
    }

        private AdminOrderExportExcelVo convertToAdminOrderExportExcelVo(AdminOrderListVo vo) {
                AdminOrderExportExcelVo excelVo = new AdminOrderExportExcelVo();
                excelVo.setId(vo.getId());
                excelVo.setOrderNo(vo.getOrderNo());
                excelVo.setUserId(vo.getUserId());
                excelVo.setTotalAmount(vo.getTotalAmount());
                excelVo.setPayStatus(vo.getPayStatus());
                excelVo.setOrderStatus(vo.getOrderStatus());
                excelVo.setShippingAddress(vo.getShippingAddress());
                excelVo.setReceiverName(vo.getReceiverName());
                excelVo.setReceiverPhone(vo.getReceiverPhone());
                excelVo.setPaidTime(vo.getPaidTime());
                excelVo.setCreateTime(vo.getCreateTime());
                return excelVo;
        }
}
