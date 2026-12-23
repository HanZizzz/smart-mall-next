package com.tongxin.smartmall.service.activity.impl;

import com.tongxin.smartmall.common.constants.ActivityConstant;
import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutBo;
import com.tongxin.smartmall.domain.bo.activity.ActivityCheckoutResultBo;
import com.tongxin.smartmall.domain.bo.activity.ActivityCreateBo;
import com.tongxin.smartmall.domain.entity.*;
import com.tongxin.smartmall.domain.vo.activity.ActivityVo;
import com.tongxin.smartmall.domain.vo.cart.CartVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.activityMapper.ActivityGroupMemberRepository;
import com.tongxin.smartmall.mapper.activityMapper.ActivityGroupRepository;
import com.tongxin.smartmall.mapper.activityMapper.ActivityRepository;
import com.tongxin.smartmall.service.activity.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

	private final ActivityRepository activityRepository;
	private final ActivityGroupRepository activityGroupRepository;
	private final ActivityGroupMemberRepository activityGroupMemberRepository;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ActivityVo create(ActivityCreateBo bo) {
		String code = bo.getActivityCode().trim().toUpperCase(Locale.ROOT);
		if (activityRepository.findByActivityCode(code).isPresent()) {
			throw new BusinessException(BizErrorCodes.ACTIVITY_CODE_EXISTS, ServiceExMessages.ACTIVITY_CODE_EXISTS);
		}
		validateCreateBo(bo);
		Activity activity = new Activity();
		copyToEntity(bo, activity);
		activity.setActivityCode(code);
		activity.setStatus(ActivityConstant.STATUS_ENABLED);
		activity.setSoldCount(0);
		if (activity.getStockLimit() == null) {
			activity.setStockLimit(0);
		}
		return toVo(activityRepository.save(activity));
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActivityVo> listForAdmin() {
		return activityRepository.findAll().stream().map(this::toVo).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActivityVo> listActive(Byte activityType) {
		LocalDateTime now = LocalDateTime.now();
		List<Activity> list;
		if (activityType == null) {
			list = activityRepository.findByStatusOrderByStartTimeDesc(ActivityConstant.STATUS_ENABLED)
					.stream()
					.filter(a -> isActive(a, now))
					.toList();
		} else {
			list = activityRepository.findActiveByType(activityType, ActivityConstant.STATUS_ENABLED, now);
		}
		return list.stream().map(this::toVo).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActivityVo> listActiveForProduct(Long productId) {
		LocalDateTime now = LocalDateTime.now();
		return List.of(
						activityRepository.findActiveProductActivity(
								ActivityConstant.TYPE_FLASH_SALE, productId, null,
								ActivityConstant.STATUS_ENABLED, now),
						activityRepository.findActiveProductActivity(
								ActivityConstant.TYPE_GROUP_BUY, productId, null,
								ActivityConstant.STATUS_ENABLED, now)
				).stream()
				.flatMap(List::stream)
				.map(this::toVo)
				.toList();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ActivityCheckoutResultBo applyOnCheckout(ActivityCheckoutBo bo) {
		ActivityCheckoutResultBo result = new ActivityCheckoutResultBo();
		if (bo.getCartItems() == null || bo.getCartItems().isEmpty()) {
			return result;
		}
		LocalDateTime now = LocalDateTime.now();
		BigDecimal merchandiseTotal = BigDecimal.ZERO;

		for (CartVo cart : bo.getCartItems()) {
			BigDecimal unitPrice = cart.getPrice();
			Activity flash = findFirstActiveProductActivity(
					ActivityConstant.TYPE_FLASH_SALE, cart.getProductId(), cart.getProductSku(), now);
			if (flash != null && flash.getActivityPrice() != null) {
				validateActivityStock(flash, cart.getQuantity());
				unitPrice = flash.getActivityPrice();
				result.getCartUnitPrices().put(cart.getId(), unitPrice);
			}
			merchandiseTotal = merchandiseTotal.add(unitPrice.multiply(BigDecimal.valueOf(cart.getQuantity())));
		}

		if (bo.getActivityId() != null) {
			Activity activity = requireActive(bo.getActivityId(), now);
			if (Objects.equals(activity.getActivityType(), ActivityConstant.TYPE_GROUP_BUY)) {
				String groupNo = joinGroupBuy(activity, bo.getUserId(), bo.getGroupNo(), bo.getOrderNo());
				result.setActivityId(activity.getId());
				result.setGroupNo(groupNo);
				for (CartVo cart : bo.getCartItems()) {
					if (activity.getProductId() != null
							&& activity.getProductId().equals(cart.getProductId())
							&& activity.getActivityPrice() != null) {
						validateActivityStock(activity, cart.getQuantity());
						result.getCartUnitPrices().put(cart.getId(), activity.getActivityPrice());
					}
				}
				merchandiseTotal = recalcTotal(bo.getCartItems(), result.getCartUnitPrices());
			}
		}

		BigDecimal fullReduction = calcBestFullReduction(merchandiseTotal, now);
		result.setActivityDiscount(fullReduction);
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void onOrderPaid(Long activityId, String groupNo, List<OrderItem> orderItems, boolean flashStockAlreadyReserved) {
		LocalDateTime now = LocalDateTime.now();
		if (!flashStockAlreadyReserved) {
			for (OrderItem item : orderItems) {
				if (item.getProduct() == null) {
					continue;
				}
				Long productId = item.getProduct().getId();
				Activity flash = findFirstActiveProductActivity(
						ActivityConstant.TYPE_FLASH_SALE, productId, item.getProductSku(), now);
				if (flash != null) {
					flash.setSoldCount(flash.getSoldCount() + item.getQuantity());
					activityRepository.save(flash);
				}
			}
		}
		if (activityId == null || groupNo == null) {
			return;
		}
		Activity activity = activityRepository.findById(activityId).orElse(null);
		if (activity == null || !Objects.equals(activity.getActivityType(), ActivityConstant.TYPE_GROUP_BUY)) {
			return;
		}
		ActivityGroup group = activityGroupRepository.findByActivityIdAndGroupNo(activityId, groupNo)
				.orElse(null);
		if (group == null) {
			return;
		}
		group.setCurrentSize(group.getCurrentSize() + 1);
		if (group.getCurrentSize() >= group.getTargetSize()) {
			group.setStatus(ActivityConstant.GROUP_STATUS_SUCCESS);
		}
		activityGroupRepository.save(group);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void reserveFlashSaleStock(Long activityId, int quantity) {
		int updated = activityRepository.reserveStock(activityId, quantity);
		if (updated == 0) {
			throw new BusinessException(
					BizErrorCodes.ACTIVITY_STOCK_INSUFFICIENT, ServiceExMessages.ACTIVITY_STOCK_INSUFFICIENT);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void releaseFlashSaleStock(Long activityId, int quantity) {
		activityRepository.releaseStock(activityId, quantity);
	}

	private BigDecimal recalcTotal(List<CartVo> carts, java.util.Map<Long, BigDecimal> overrides) {
		BigDecimal total = BigDecimal.ZERO;
		for (CartVo cart : carts) {
			BigDecimal price = overrides.getOrDefault(cart.getId(), cart.getPrice());
			total = total.add(price.multiply(BigDecimal.valueOf(cart.getQuantity())));
		}
		return total;
	}

	private String joinGroupBuy(Activity activity, Long userId, String groupNo, String orderNo) {
		LocalDateTime now = LocalDateTime.now();
		ActivityGroup group;
		if (groupNo != null && !groupNo.isBlank()) {
			group = activityGroupRepository.findByActivityIdAndGroupNo(activity.getId(), groupNo.trim())
					.orElseThrow(() -> new BusinessException(
							BizErrorCodes.ACTIVITY_GROUP_NOT_FOUND, ServiceExMessages.ACTIVITY_GROUP_NOT_FOUND));
			if (group.getExpireTime().isBefore(now)) {
				throw new BusinessException(BizErrorCodes.ACTIVITY_GROUP_EXPIRED, ServiceExMessages.ACTIVITY_GROUP_EXPIRED);
			}
			if (group.getCurrentSize() >= group.getTargetSize()) {
				throw new BusinessException(BizErrorCodes.ACTIVITY_GROUP_FULL, ServiceExMessages.ACTIVITY_GROUP_FULL);
			}
		} else {
			group = new ActivityGroup();
			group.setActivityId(activity.getId());
			group.setGroupNo(generateGroupNo());
			group.setLeaderUserId(userId);
			group.setTargetSize(activity.getGroupSize() != null ? activity.getGroupSize() : 2);
			int hours = activity.getGroupDurationHours() != null ? activity.getGroupDurationHours() : 24;
			group.setExpireTime(now.plusHours(hours));
			group.setCurrentSize(0);
			group.setStatus(ActivityConstant.GROUP_STATUS_ONGOING);
			group = activityGroupRepository.save(group);
		}
		Long groupId = group.getId();
		if (activityGroupMemberRepository.findByGroupIdAndUserId(groupId, userId).isEmpty()) {
			ActivityGroupMember member = new ActivityGroupMember();
			member.setGroupId(groupId);
			member.setUserId(userId);
			member.setOrderNo(orderNo);
			activityGroupMemberRepository.save(member);
		}
		return group.getGroupNo();
	}

	private BigDecimal calcBestFullReduction(BigDecimal orderAmount, LocalDateTime now) {
		BigDecimal best = BigDecimal.ZERO;
		for (Activity activity : activityRepository.findActiveByType(
				ActivityConstant.TYPE_FULL_REDUCTION, ActivityConstant.STATUS_ENABLED, now)) {
			if (activity.getMinAmount() != null && orderAmount.compareTo(activity.getMinAmount()) < 0) {
				continue;
			}
			BigDecimal discount = BigDecimal.ZERO;
			if (activity.getDiscountAmount() != null) {
				discount = activity.getDiscountAmount();
			} else if (activity.getDiscountRate() != null) {
				discount = orderAmount.multiply(BigDecimal.ONE.subtract(activity.getDiscountRate()))
						.setScale(2, RoundingMode.HALF_UP);
			}
			if (discount.compareTo(best) > 0) {
				best = discount;
			}
		}
		return best.min(orderAmount);
	}

	private Activity findFirstActiveProductActivity(Byte type, Long productId, String skuCode, LocalDateTime now) {
		if (productId == null) {
			return null;
		}
		List<Activity> list = activityRepository.findActiveProductActivity(
				type, productId, skuCode, ActivityConstant.STATUS_ENABLED, now);
		return list.isEmpty() ? null : list.get(0);
	}

	private void validateActivityStock(Activity activity, int quantity) {
		if (activity.getStockLimit() != null && activity.getStockLimit() > 0) {
			int remain = activity.getStockLimit() - activity.getSoldCount();
			if (remain < quantity) {
				throw new BusinessException(
						BizErrorCodes.ACTIVITY_STOCK_INSUFFICIENT, ServiceExMessages.ACTIVITY_STOCK_INSUFFICIENT);
			}
		}
	}

	private Activity requireActive(Long activityId, LocalDateTime now) {
		Activity activity = activityRepository.findById(activityId)
				.orElseThrow(() -> new BusinessException(
						BizErrorCodes.ACTIVITY_NOT_FOUND, ServiceExMessages.ACTIVITY_NOT_FOUND));
		if (!isActive(activity, now)) {
			throw new BusinessException(BizErrorCodes.ACTIVITY_NOT_ACTIVE, ServiceExMessages.ACTIVITY_NOT_ACTIVE);
		}
		return activity;
	}

	private boolean isActive(Activity activity, LocalDateTime now) {
		return Objects.equals(activity.getStatus(), ActivityConstant.STATUS_ENABLED)
				&& !activity.getStartTime().isAfter(now)
				&& !activity.getEndTime().isBefore(now);
	}

	private void validateCreateBo(ActivityCreateBo bo) {
		byte type = bo.getActivityType();
		if (type == ActivityConstant.TYPE_FLASH_SALE || type == ActivityConstant.TYPE_GROUP_BUY) {
			if (bo.getProductId() == null || bo.getActivityPrice() == null) {
				throw new BusinessException(BizErrorCodes.PARAM_ERROR, "秒杀/团购需指定商品与活动价");
			}
		}
		if (type == ActivityConstant.TYPE_FULL_REDUCTION) {
			if (bo.getMinAmount() == null
					|| (bo.getDiscountAmount() == null && bo.getDiscountRate() == null)) {
				throw new BusinessException(BizErrorCodes.PARAM_ERROR, "满减需指定门槛与优惠");
			}
		}
		if (type == ActivityConstant.TYPE_GROUP_BUY && (bo.getGroupSize() == null || bo.getGroupSize() < 2)) {
			throw new BusinessException(BizErrorCodes.PARAM_ERROR, "团购成团人数至少为2");
		}
	}

	private void copyToEntity(ActivityCreateBo bo, Activity activity) {
		activity.setName(bo.getName());
		activity.setActivityType(bo.getActivityType());
		activity.setProductId(bo.getProductId());
		activity.setSkuCode(bo.getSkuCode());
		activity.setActivityPrice(bo.getActivityPrice());
		activity.setStockLimit(bo.getStockLimit() != null ? bo.getStockLimit() : 0);
		activity.setMinAmount(bo.getMinAmount());
		activity.setDiscountAmount(bo.getDiscountAmount());
		activity.setDiscountRate(bo.getDiscountRate());
		activity.setGroupSize(bo.getGroupSize());
		activity.setGroupDurationHours(bo.getGroupDurationHours());
		activity.setRuleJson(bo.getRuleJson());
		activity.setStartTime(bo.getStartTime());
		activity.setEndTime(bo.getEndTime());
	}

	private String generateGroupNo() {
		return "G" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
	}

	private ActivityVo toVo(Activity activity) {
		ActivityVo vo = new ActivityVo();
		vo.setId(activity.getId());
		vo.setActivityCode(activity.getActivityCode());
		vo.setName(activity.getName());
		vo.setActivityType(activity.getActivityType());
		vo.setProductId(activity.getProductId());
		vo.setSkuCode(activity.getSkuCode());
		vo.setActivityPrice(activity.getActivityPrice());
		vo.setStockLimit(activity.getStockLimit());
		vo.setSoldCount(activity.getSoldCount());
		vo.setMinAmount(activity.getMinAmount());
		vo.setDiscountAmount(activity.getDiscountAmount());
		vo.setDiscountRate(activity.getDiscountRate());
		vo.setGroupSize(activity.getGroupSize());
		vo.setGroupDurationHours(activity.getGroupDurationHours());
		vo.setRuleJson(activity.getRuleJson());
		vo.setStartTime(activity.getStartTime());
		vo.setEndTime(activity.getEndTime());
		vo.setStatus(activity.getStatus());
		return vo;
	}
}
