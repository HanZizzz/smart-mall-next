package com.tongxin.smartmall.exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Title: BusinessException
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.exceptions
 * @Date: 2026/1/29 21:11
 * @Description: 业务异常类
 * 用于表示用户操作或业务规则导致的预期异常（非系统错误）
 */
@Getter
public class BusinessException extends RuntimeException{
	/**
	 * 业务错误码
	 */
	private final String code;

	/**
	 * 构造函数：仅消息
	 */
	public BusinessException(String message) {
		super(message);
		this.code = "BIZ_ERROR"; // 默认错误码
	}

	/**
	 * 构造函数：带错误码和消息（推荐）
	 */
	public BusinessException(String code, String message) {
		super(message);
		this.code = code;
	}

	/**
	 * 构造函数：带消息和 cause（用于包装其他异常，较少用）
	 */
	public BusinessException(String message, Throwable cause) {
		super(message, cause);
		this.code = "BIZ_ERROR";
	}
}
