package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Title: FavoriteStatusConstant
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/4/20 16:35
 * @Description: 收藏状态常量类
 */
@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FavoriteStatusConstant {

	@Getter
	@AllArgsConstructor
	public enum StatusEnum {
		CANCELED(0, "已取消"),
		FAVORITED(1, "已收藏"),
		;

		private final Integer code;
		private final String desc;

		public static StatusEnum getByCode(Integer code) {
			for (StatusEnum status : values()) {
				if (status.getCode().equals(code)) {
					return status;
				}
			}
			throw new IllegalArgumentException("无效的收藏状态码：" + code);
		}
	}
}
