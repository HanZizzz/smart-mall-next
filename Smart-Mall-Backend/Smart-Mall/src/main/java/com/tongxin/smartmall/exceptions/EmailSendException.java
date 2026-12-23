package com.tongxin.smartmall.exceptions;

import com.tongxin.smartmall.common.constants.EmailErrorCode;
import lombok.Getter;

/**
 * @Title: EmailSendException
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.exceptions
 * @Date: 2026/1/31 15:57
 * @Description: 邮件发送异常
 */
@Getter
public class EmailSendException extends RuntimeException {
	/**
	 * 业务错误码
	 */
	private final String errorCode;

	/**
	 * 出错邮箱
	 */
	private final String email;

	/**
	 * 使用默认错误码
	 */
	public EmailSendException(String email, String message) {
		this(EmailErrorCode.EMAIL_SEND_FAIL, email, message);
	}

	/**
	 * 使用默认错误码，包含原因
	 */
	public EmailSendException(String email, String message,Throwable cause) {
		this(EmailErrorCode.EMAIL_SEND_FAIL, email, message, cause);
	}

	/**
	 * 指定错误码
	 */
	public EmailSendException(String errorCode, String email,String message ) {
		super(buildMessage(errorCode, email, message));
		this.email = email;
		this.errorCode = errorCode;
	}

	/**
	 * 指定错误码，包含原因
	 */
	public EmailSendException(String errorCode, String email,String message, Throwable cause) {
		super(buildMessage(errorCode, email, message), cause);
		this.email = email;
		this.errorCode = errorCode;
	}

	/**
	 * 构建异常消息
	 */
	private static String buildMessage(String errorCode, String email, String message) {
		return String.format("[%s] %s (邮箱: %s)", errorCode, email, message);
	}

	/**
	 * 获取错误详情（便于日志记录）
	 */
	public String getErrorDetails() {
		return String.format("错误码: %s, 邮箱: %s, 消息: %s",
				errorCode, email, getMessage());
	}
}
