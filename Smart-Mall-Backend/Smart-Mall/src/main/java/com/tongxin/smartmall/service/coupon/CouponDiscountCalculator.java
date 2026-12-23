package com.tongxin.smartmall.service.coupon;

import com.tongxin.smartmall.common.constants.CouponConstant;
import com.tongxin.smartmall.domain.entity.Coupon;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 优惠金额计算
 */
public final class CouponDiscountCalculator {

	private CouponDiscountCalculator() {
	}

	public static BigDecimal calculate(Coupon coupon, BigDecimal orderAmount) {
		if (coupon == null || orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		BigDecimal min = coupon.getMinAmount() != null ? coupon.getMinAmount() : BigDecimal.ZERO;
		if (orderAmount.compareTo(min) < 0) {
			return BigDecimal.ZERO;
		}

		byte type = coupon.getCouponType() != null ? coupon.getCouponType() : CouponConstant.Type.FULL_REDUCTION;
		BigDecimal discount = switch (type) {
			case CouponConstant.Type.DISCOUNT_RATE -> calculateRate(orderAmount, coupon.getDiscountRate());
			case CouponConstant.Type.NO_THRESHOLD -> cap(orderAmount, coupon.getDiscountAmount());
			default -> cap(orderAmount, coupon.getDiscountAmount());
		};
		return discount.setScale(2, RoundingMode.HALF_UP);
	}

	private static BigDecimal calculateRate(BigDecimal orderAmount, BigDecimal rate) {
		if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ONE) > 0) {
			return BigDecimal.ZERO;
		}
		BigDecimal pay = orderAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
		return orderAmount.subtract(pay).max(BigDecimal.ZERO);
	}

	private static BigDecimal cap(BigDecimal orderAmount, BigDecimal discount) {
		if (discount == null || discount.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		return discount.min(orderAmount);
	}
}
