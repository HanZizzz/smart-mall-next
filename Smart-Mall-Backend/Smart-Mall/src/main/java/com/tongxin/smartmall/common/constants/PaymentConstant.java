package com.tongxin.smartmall.common.constants;

/**
 * 支付流水常量（与 payment_record 表、模拟支付一致）
 */
public final class PaymentConstant {

	private PaymentConstant() {
	}

	public static final class Channel {
		public static final byte NONE = 0;
		public static final byte ALIPAY = 1;
		public static final byte WECHAT = 2;

		private Channel() {
		}
	}

	/** 支付流水状态 */
	public static final class RecordStatus {
		public static final byte PENDING = 0;
		public static final byte SUCCESS = 1;
		public static final byte FAILED = 2;
		public static final byte CLOSED = 3;

		private RecordStatus() {
		}
	}

	/** 模拟支付流水号前缀 */
	public static final String MOCK_TRADE_NO_PREFIX = "MOCK-";
}
