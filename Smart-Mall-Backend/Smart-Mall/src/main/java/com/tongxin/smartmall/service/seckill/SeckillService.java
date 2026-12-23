package com.tongxin.smartmall.service.seckill;

import com.tongxin.smartmall.common.constants.ActivityConstant;
import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.OrderStatusConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.vo.activity.ActivityVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.activityMapper.ActivityRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderInfoRepository;
import com.tongxin.smartmall.mapper.orderMapper.OrderItemRepository;
import com.tongxin.smartmall.mapper.productMapper.ProductMapper;
import com.tongxin.smartmall.mapper.seckillMapper.SeckillOrderRepository;
import com.tongxin.smartmall.mapper.userMapper.UserAddressRepository;
import com.tongxin.smartmall.service.activity.ActivityService;
import com.tongxin.smartmall.service.notification.NotificationService;
import com.tongxin.smartmall.service.product.ProductSkuService;
import com.tongxin.smartmall.service.statemachine.OrderStateMachine;
import com.tongxin.smartmall.service.statemachine.StateTransitionContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillService {

	private static final int PAY_TIMEOUT_MINUTES = 15;
	private static final int MAX_PER_USER = 1;

	private final ActivityRepository activityRepository;
	private final ActivityService activityService;
	private final SeckillStockService seckillStockService;
	private final SeckillOrderRepository seckillOrderRepository;
	private final OrderInfoRepository orderInfoRepository;
	private final OrderItemRepository orderItemRepository;
	private final UserAddressRepository userAddressRepository;
	private final ProductMapper productMapper;
	private final ProductSkuService productSkuService;
	private final OrderStateMachine orderStateMachine;
	private final NotificationService notificationService;

	public List<ActivityVo> listActiveFlashSales() {
		return activityService.listActive(ActivityConstant.TYPE_FLASH_SALE);
	}

	@Transactional(rollbackFor = Exception.class)
	public OrderInfo placeOrder(String activityCode, Long userId, Long addressId, int quantity) {
		if (quantity < 1) {
			throw new BusinessException(BizErrorCodes.PARAM_ERROR, "数量无效");
		}
		String code = activityCode.trim().toUpperCase(Locale.ROOT);
		Activity activity = activityRepository.findByActivityCode(code)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.ACTIVITY_NOT_FOUND, ServiceExMessages.ACTIVITY_NOT_FOUND));
		LocalDateTime now = LocalDateTime.now();
		if (!Objects.equals(activity.getStatus(), ActivityConstant.STATUS_ENABLED)
				|| activity.getStartTime().isAfter(now) || activity.getEndTime().isBefore(now)
				|| !Objects.equals(activity.getActivityType(), ActivityConstant.TYPE_FLASH_SALE)) {
			throw new BusinessException(BizErrorCodes.ACTIVITY_NOT_ACTIVE, ServiceExMessages.ACTIVITY_NOT_ACTIVE);
		}
		if (!seckillStockService.tryAcquireUserLimit(activity.getId(), userId, MAX_PER_USER)) {
			throw new BusinessException(BizErrorCodes.PARAM_ERROR, "已达秒杀限购");
		}
		seckillStockService.warmStock(activity);
		if (!seckillStockService.tryDeduct(activity.getId(), quantity)) {
			throw new BusinessException(BizErrorCodes.ACTIVITY_STOCK_INSUFFICIENT, ServiceExMessages.ACTIVITY_STOCK_INSUFFICIENT);
		}
		try {
			activityService.reserveFlashSaleStock(activity.getId(), quantity);
		} catch (RuntimeException ex) {
			seckillStockService.restore(activity.getId(), quantity);
			throw ex;
		}

		UserAddress address = userAddressRepository.findById(addressId)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.ADDRESS_NOT_FOUND, ServiceExMessages.ADDRESS_NOT_FOUND));
		if (!address.getUser().getId().equals(userId)) {
			seckillStockService.restore(activity.getId(), quantity);
			activityService.releaseFlashSaleStock(activity.getId(), quantity);
			throw new BusinessException(BizErrorCodes.ADDRESS_BELONG_ERROR, "收货地址不属于当前用户");
		}
		Product product = productMapper.selectProductById(activity.getProductId());
		if (product == null) {
			seckillStockService.restore(activity.getId(), quantity);
			activityService.releaseFlashSaleStock(activity.getId(), quantity);
			throw new BusinessException(BizErrorCodes.PRODUCT_NOT_FOUND, "商品不存在");
		}
		productSkuService.validateStock(product.getId(), activity.getSkuCode(), quantity);

		String orderNo = "SK" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase(Locale.ROOT);
		BigDecimal unitPrice = activity.getActivityPrice() != null ? activity.getActivityPrice() : product.getPrice();
		BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));

		OrderInfo order = new OrderInfo();
		order.setOrderNo(orderNo);
		order.setUserId(userId);
		order.setAddressId(address.getId());
		order.setTotalAmount(total);
		order.setActualAmount(total);
		order.setDiscountAmount(BigDecimal.ZERO);
		order.setActivityId(activity.getId());
		order.setPaymentMethod((byte) 0);
		order.setPaymentStatus((byte) 0);
		order.setShippingName(address.getRecipient());
		order.setShippingPhone(address.getPhone());
		order.setShippingAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
		order.setCreateTime(now);
		order.setUpdateTime(now);
		OrderInfo saved = orderInfoRepository.save(order);

		OrderItem item = new OrderItem();
		item.setOrder(saved);
		Product pRef = new Product();
		pRef.setId(product.getId());
		item.setProduct(pRef);
		item.setProductSku(activity.getSkuCode());
		item.setProductName(product.getName());
		item.setProductPrice(unitPrice);
		item.setQuantity(quantity);
		item.setSubtotal(total);
		item.setProductImage(product.getMainImage());
		item.setCreateTime(now);
		orderItemRepository.save(item);

		StateTransitionContext ctx = StateTransitionContext.builder()
				.operatorId(userId).operatorType("user").remark("秒杀下单").build();
		orderStateMachine.transition(saved, OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT, ctx);
		saved = orderInfoRepository.save(saved);

		SeckillOrder seckillOrder = new SeckillOrder();
		seckillOrder.setActivityId(activity.getId());
		seckillOrder.setOrderNo(orderNo);
		seckillOrder.setUserId(userId);
		seckillOrder.setQuantity(quantity);
		seckillOrder.setStatus((byte) 0);
		seckillOrder.setExpireTime(now.plusMinutes(PAY_TIMEOUT_MINUTES));
		seckillOrder.setCreateTime(now);
		seckillOrderRepository.save(seckillOrder);

		notificationService.notifyOrderEvent(userId, orderNo, "秒杀订单已创建", "请在 " + PAY_TIMEOUT_MINUTES + " 分钟内完成支付，订单号：" + orderNo);
		return saved;
	}

	@Transactional(rollbackFor = Exception.class)
	public void releaseExpiredOrders() {
		LocalDateTime now = LocalDateTime.now();
		List<SeckillOrder> expired = seckillOrderRepository.findByStatusAndExpireTimeBefore((byte) 0, now);
		for (SeckillOrder so : expired) {
			try {
				releaseOne(so);
			} catch (Exception e) {
				log.warn("释放超时秒杀订单失败 orderNo={}: {}", so.getOrderNo(), e.getMessage());
			}
		}
	}

	private void releaseOne(SeckillOrder so) {
		OrderInfo order = orderInfoRepository.findByOrderNo(so.getOrderNo()).orElse(null);
		if (order != null && OrderStatusConstant.OrderStatusEnum.PENDING_PAYMENT.getCode().byteValue() == order.getOrderStatus()) {
			StateTransitionContext ctx = StateTransitionContext.builder()
					.operatorId(so.getUserId()).operatorType("system").remark("秒杀超时未支付").build();
			orderStateMachine.transition(order, OrderStatusConstant.OrderStatusEnum.CANCELED, ctx);
			order.setCancelTime(LocalDateTime.now());
			orderInfoRepository.save(order);
		}
		activityService.releaseFlashSaleStock(so.getActivityId(), so.getQuantity());
		seckillStockService.restore(so.getActivityId(), so.getQuantity());
		so.setStatus((byte) 3);
		seckillOrderRepository.save(so);
	}

	public void warmUpcomingActivities() {
		LocalDateTime now = LocalDateTime.now();
		activityRepository.findActiveByType(ActivityConstant.TYPE_FLASH_SALE, ActivityConstant.STATUS_ENABLED, now)
				.forEach(seckillStockService::warmStock);
	}
}
