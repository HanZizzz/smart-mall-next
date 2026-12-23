package com.tongxin.smartmall.common.constants;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Title: RegexConstants
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.common.constants
 * @Date: 2026/1/28 20:41
 * @Description: 正则常量类
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RegexConstants {

	/**
	 * 用户名：
	 * - 6-20位
	 * - 字母、数字、下划线组成
	 */
	public static final String USERNAME = "^[a-zA-Z0-9_]{3,20}$";

	/**
	 * 密码：
	 * - 8-16位
	 * - 必须包含字母和数字（可选：加特殊字符）
	 */
	public static final String PASSWORD = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,16}$";

	//	/** 邮箱（用 @Email 注解） */
//	public static final String EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,} $ ";

	/**
	 * 中国大陆手机号：
	 * - 11位数字
	 * - 以 1 开头
	 * - 第二位为 3-9（运营商号段）
	 */
	public static final String PHONE = "^1[3-9]\\d{9}$";

	/**
	 * 昵称：
	 * - 1-8位任意非空白字符（中文/英文/数字/符号都支持）
	 */
	// public static final String NICKNAME = "^[\u4e00-\u9fa5a-zA-Z0-9_]{1,8}$";
	public static final String NICKNAME = "^.{1,8}$";

	/**
	 * 验证码：
	 * - 6位
	 * - 纯数组组成的字符串
	 */
	public static final String VERIFICATION_CODE = "^\\d{6}$";

	/**
	 * 收件人：
	 * - 1-10位任意非空白字符（中文/英文/数字都支持）
	 */
	public static final String RECIPIENT = "^.{1,10}$";

	/**
	 * 详细地址：
	 * - 1-50位任意非空白字符
	 */
	public static final String DETAIL_ADDRESS = "^.{1,50}$";

	public static final String BIRTHDAY = "yyyy-MM-dd";
}
