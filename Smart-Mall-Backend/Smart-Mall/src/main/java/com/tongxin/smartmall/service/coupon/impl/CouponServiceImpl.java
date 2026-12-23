package com.tongxin.smartmall.service.coupon.impl;

import com.tongxin.smartmall.common.constants.BizErrorCodes;
import com.tongxin.smartmall.common.constants.CouponConstant;
import com.tongxin.smartmall.common.constants.ServiceExMessages;
import com.tongxin.smartmall.domain.bo.coupon.CouponCreateBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponListBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponPreviewBo;
import com.tongxin.smartmall.domain.bo.coupon.CouponReceiveBo;
import com.tongxin.smartmall.domain.entity.Coupon;
import com.tongxin.smartmall.domain.entity.UserCoupon;
import com.tongxin.smartmall.domain.vo.coupon.CouponAdminVo;
import com.tongxin.smartmall.domain.vo.coupon.CouponPreviewVo;
import com.tongxin.smartmall.domain.vo.coupon.UserCouponVo;
import com.tongxin.smartmall.exceptions.BusinessException;
import com.tongxin.smartmall.mapper.couponMapper.CouponRepository;
import com.tongxin.smartmall.mapper.couponMapper.UserCouponRepository;
import com.tongxin.smartmall.service.coupon.CouponDiscountCalculator;
import com.tongxin.smartmall.service.coupon.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

	private final CouponRepository couponRepository;
	private final UserCouponRepository userCouponRepository;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CouponAdminVo createCoupon(CouponCreateBo bo) {
		String code = bo.getCouponCode().trim().toUpperCase(Locale.ROOT);
		if (couponRepository.findByCouponCodeIgnoreCase(code).isPresent()) {
			throw new BusinessException(BizErrorCodes.COUPON_CODE_EXISTS, ServiceExMessages.COUPON_CODE_EXISTS);
		}
		if (bo.getEndTime().isBefore(bo.getStartTime())) {
			throw new BusinessException(BizErrorCodes.COUPON_INVALID, ServiceExMessages.COUPON_TIME_INVALID);
		}
		validateCouponTypeFields(bo.getCouponType(), bo.getDiscountAmount(), bo.getDiscountRate());

		Coupon coupon = new Coupon();
		coupon.setCouponCode(code);
		coupon.setName(bo.getName().trim());
		coupon.setCouponType(bo.getCouponType());
		coupon.setDiscountAmount(bo.getDiscountAmount());
		coupon.setDiscountRate(bo.getDiscountRate());
		coupon.setMinAmount(bo.getMinAmount());
		coupon.setTotalCount(bo.getTotalCount() != null ? bo.getTotalCount() : 0);
		coupon.setReceivedCount(0);
		coupon.setPerUserLimit(bo.getPerUserLimit() != null ? bo.getPerUserLimit() : 1);
		coupon.setStartTime(bo.getStartTime());
		coupon.setEndTime(bo.getEndTime());
		coupon.setStatus(CouponConstant.Status.ENABLED);

		return toAdminVo(couponRepository.save(coupon));
	}

	@Override
	@Transactional(readOnly = true)
	public List<CouponAdminVo> listCouponsForAdmin() {
		return couponRepository.findAll().stream()
				.sorted(Comparator.comparing(Coupon::getId).reversed())
				.map(this::toAdminVo)
				.toList();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public UserCouponVo receiveCoupon(CouponReceiveBo bo) {
		Long userId = bo.getUserId();
		String couponCode = bo.getCouponCode();
		Coupon coupon = loadEnabledCoupon(couponCode);
		ensureCouponInValidPeriod(coupon);

		long owned = userCouponRepository.countByUserIdAndCouponId(userId, coupon.getId());
		if (owned >= coupon.getPerUserLimit()) {
			throw new BusinessException(BizErrorCodes.COUPON_RECEIVE_LIMIT,
					ServiceExMessages.COUPON_RECEIVE_LIMIT);
		}

		if (coupon.getTotalCount() > 0 && coupon.getReceivedCount() >= coupon.getTotalCount()) {
			throw new BusinessException(BizErrorCodes.COUPON_OUT_OF_STOCK, ServiceExMessages.COUPON_OUT_OF_STOCK);
		}

		int updated = couponRepository.incrementReceivedCount(coupon.getId());
		if (coupon.getTotalCount() > 0 && updated == 0) {
			throw new BusinessException(BizErrorCodes.COUPON_OUT_OF_STOCK, ServiceExMessages.COUPON_OUT_OF_STOCK);
		}

		UserCoupon userCoupon = new UserCoupon();
		userCoupon.setUserId(userId);
		userCoupon.setCouponId(coupon.getId());
		userCoupon.setStatus(CouponConstant.UserCouponStatus.UNUSED);
		userCoupon = userCouponRepository.save(userCoupon);

		log.info("用户领取优惠券 | userId={} | code={} | userCouponId={}", userId, coupon.getCouponCode(), userCoupon.getId());
		return toUserCouponVo(userCoupon, coupon);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public List<UserCouponVo> listMyCoupons(CouponListBo bo) {
		Byte queryStatus = bo.getStatus() != null ? bo.getStatus() : CouponConstant.UserCouponStatus.UNUSED;
		return userCouponRepository.findByUserIdAndStatusOrderByReceiveTimeDesc(bo.getUserId(), queryStatus).stream()
				.map(uc -> {
					Coupon coupon = couponRepository.findById(uc.getCouponId()).orElse(null);
					if (coupon != null) {
						markExpiredIfNeeded(uc, coupon);
					}
					return toUserCouponVo(uc, coupon);
				})
				.filter(vo -> vo.getCouponCode() != null)
				.toList();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CouponPreviewVo preview(CouponPreviewBo bo) {
		UserCoupon userCoupon = resolveUserCoupon(bo.getUserId(), bo.getUserCouponId(), bo.getCouponCode());
		Coupon coupon = couponRepository.findById(userCoupon.getCouponId())
				.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));

		validateUserCouponUsable(userCoupon, coupon);
		BigDecimal discount = CouponDiscountCalculator.calculate(coupon, bo.getOrderAmount());
		if (discount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException(BizErrorCodes.COUPON_NOT_APPLICABLE, ServiceExMessages.COUPON_NOT_APPLICABLE);
		}

		CouponPreviewVo vo = new CouponPreviewVo();
		vo.setUserCouponId(userCoupon.getId());
		vo.setCouponCode(coupon.getCouponCode());
		vo.setCouponName(coupon.getName());
		vo.setOrderAmount(bo.getOrderAmount());
		vo.setDiscountAmount(discount);
		vo.setPayableAmount(bo.getOrderAmount().subtract(discount).max(BigDecimal.ZERO));
		return vo;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BigDecimal applyUserCouponOnOrder(Long userId, Long userCouponId, BigDecimal orderAmount, String orderNo) {
		if (userCouponId == null) {
			return BigDecimal.ZERO;
		}
		UserCoupon userCoupon = userCouponRepository.findByIdAndUserId(userCouponId, userId)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));

		Coupon coupon = couponRepository.findById(userCoupon.getCouponId())
				.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));

		validateUserCouponUsable(userCoupon, coupon);
		BigDecimal discount = CouponDiscountCalculator.calculate(coupon, orderAmount);
		if (discount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException(BizErrorCodes.COUPON_NOT_APPLICABLE, ServiceExMessages.COUPON_NOT_APPLICABLE);
		}

		userCoupon.setStatus(CouponConstant.UserCouponStatus.USED);
		userCoupon.setOrderNo(orderNo);
		userCoupon.setUseTime(LocalDateTime.now());
		userCouponRepository.save(userCoupon);

		log.info("订单核销优惠券 | orderNo={} | userCouponId={} | discount={}", orderNo, userCouponId, discount);
		return discount;
	}

	private UserCoupon resolveUserCoupon(Long userId, Long userCouponId, String couponCode) {
		if (userCouponId != null) {
			return userCouponRepository.findByIdAndUserId(userCouponId, userId)
					.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));
		}
		if (couponCode == null || couponCode.isBlank()) {
			throw new BusinessException(BizErrorCodes.PARAM_ERROR, "请提供 userCouponId 或 couponCode");
		}
		Coupon coupon = loadEnabledCoupon(couponCode);
		UserCoupon existing = userCouponRepository
				.findFirstByUserIdAndCouponIdAndStatusOrderByReceiveTimeDesc(
						userId, coupon.getId(), CouponConstant.UserCouponStatus.UNUSED)
				.orElse(null);
		if (existing != null) {
			return existing;
		}
		CouponReceiveBo receiveBo = new CouponReceiveBo();
		receiveBo.setUserId(userId);
		receiveBo.setCouponCode(couponCode);
		receiveCoupon(receiveBo);
		return userCouponRepository
				.findFirstByUserIdAndCouponIdAndStatusOrderByReceiveTimeDesc(
						userId, coupon.getId(), CouponConstant.UserCouponStatus.UNUSED)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));
	}

	private Coupon loadEnabledCoupon(String couponCode) {
		return couponRepository.findByCouponCodeIgnoreCaseAndStatus(
						couponCode.trim(), CouponConstant.Status.ENABLED)
				.orElseThrow(() -> new BusinessException(BizErrorCodes.COUPON_NOT_FOUND, ServiceExMessages.COUPON_NOT_FOUND));
	}

	private void ensureCouponInValidPeriod(Coupon coupon) {
		LocalDateTime now = LocalDateTime.now();
		if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
			throw new BusinessException(BizErrorCodes.COUPON_EXPIRED, ServiceExMessages.COUPON_EXPIRED);
		}
	}

	private void validateUserCouponUsable(UserCoupon userCoupon, Coupon coupon) {
		if (!Objects.equals(userCoupon.getStatus(), CouponConstant.UserCouponStatus.UNUSED)) {
			throw new BusinessException(BizErrorCodes.COUPON_ALREADY_USED, ServiceExMessages.COUPON_ALREADY_USED);
		}
		if (!Objects.equals(coupon.getStatus(), CouponConstant.Status.ENABLED)) {
			throw new BusinessException(BizErrorCodes.COUPON_DISABLED, ServiceExMessages.COUPON_DISABLED);
		}
		ensureCouponInValidPeriod(coupon);
		markExpiredIfNeeded(userCoupon, coupon);
		if (Objects.equals(userCoupon.getStatus(), CouponConstant.UserCouponStatus.EXPIRED)) {
			throw new BusinessException(BizErrorCodes.COUPON_EXPIRED, ServiceExMessages.COUPON_EXPIRED);
		}
	}

	private void markExpiredIfNeeded(UserCoupon userCoupon, Coupon coupon) {
		if (Objects.equals(userCoupon.getStatus(), CouponConstant.UserCouponStatus.UNUSED)
				&& LocalDateTime.now().isAfter(coupon.getEndTime())) {
			userCoupon.setStatus(CouponConstant.UserCouponStatus.EXPIRED);
			userCouponRepository.save(userCoupon);
		}
	}

	private static void validateCouponTypeFields(Byte type, BigDecimal amount, BigDecimal rate) {
		if (type == null) {
			throw new BusinessException(BizErrorCodes.COUPON_INVALID, ServiceExMessages.COUPON_INVALID);
		}
		if (type == CouponConstant.Type.DISCOUNT_RATE) {
			if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ONE) > 0) {
				throw new BusinessException(BizErrorCodes.COUPON_INVALID, ServiceExMessages.COUPON_INVALID);
			}
		} else if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new BusinessException(BizErrorCodes.COUPON_INVALID, ServiceExMessages.COUPON_INVALID);
		}
	}

	private CouponAdminVo toAdminVo(Coupon c) {
		CouponAdminVo vo = new CouponAdminVo();
		vo.setId(c.getId());
		vo.setCouponCode(c.getCouponCode());
		vo.setName(c.getName());
		vo.setCouponType(c.getCouponType());
		vo.setDiscountAmount(c.getDiscountAmount());
		vo.setDiscountRate(c.getDiscountRate());
		vo.setMinAmount(c.getMinAmount());
		vo.setTotalCount(c.getTotalCount());
		vo.setReceivedCount(c.getReceivedCount());
		vo.setPerUserLimit(c.getPerUserLimit());
		vo.setStartTime(c.getStartTime());
		vo.setEndTime(c.getEndTime());
		vo.setStatus(c.getStatus());
		return vo;
	}

	private UserCouponVo toUserCouponVo(UserCoupon uc, Coupon coupon) {
		UserCouponVo vo = new UserCouponVo();
		vo.setUserCouponId(uc.getId());
		vo.setStatus(uc.getStatus());
		vo.setReceiveTime(uc.getReceiveTime());
		if (coupon == null) {
			return vo;
		}
		vo.setCouponId(coupon.getId());
		vo.setCouponCode(coupon.getCouponCode());
		vo.setName(coupon.getName());
		vo.setCouponType(coupon.getCouponType());
		vo.setDiscountAmount(coupon.getDiscountAmount());
		vo.setDiscountRate(coupon.getDiscountRate());
		vo.setMinAmount(coupon.getMinAmount());
		vo.setEndTime(coupon.getEndTime());
		return vo;
	}
}
