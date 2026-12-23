package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 优惠券常量（与 coupon / user_coupon 表一致）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CouponConstant {

	public static final class Type {
		/** 满减 */
		public static final byte FULL_REDUCTION = 1;
		/** 折扣 */
		public static final byte DISCOUNT_RATE = 2;
		/** 无门槛立减 */
		public static final byte NO_THRESHOLD = 3;

		private Type() {
		}
	}

	public static final class Status {
		public static final byte DISABLED = 0;
		public static final byte ENABLED = 1;

		private Status() {
		}
	}

	public static final class UserCouponStatus {
		public static final byte UNUSED = 0;
		public static final byte USED = 1;
		public static final byte EXPIRED = 2;

		private UserCouponStatus() {
		}
	}
}
