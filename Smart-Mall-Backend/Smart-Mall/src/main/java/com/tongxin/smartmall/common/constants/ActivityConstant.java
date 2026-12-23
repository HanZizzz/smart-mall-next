package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ActivityConstant {

	public static final byte TYPE_FLASH_SALE = 1;
	public static final byte TYPE_FULL_REDUCTION = 2;
	public static final byte TYPE_GROUP_BUY = 3;

	public static final byte STATUS_DISABLED = 0;
	public static final byte STATUS_ENABLED = 1;

	public static final byte GROUP_STATUS_ONGOING = 0;
	public static final byte GROUP_STATUS_SUCCESS = 1;
	public static final byte GROUP_STATUS_FAILED = 2;
}
