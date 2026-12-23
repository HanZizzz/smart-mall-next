package com.tongxin.smartmall.domain.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Title: CustomMessage
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.domain.http
 * @Date: 2026/1/26 0:10
 * @param <T> 响应数据的类型
 * @Description: 统一响应消息体（天然支持 JSON 序列化）
 */
@Data
public class CustomMessage<T> {
	/** 业务状态码，如 200=成功, 400=参数错误, 500=服务器错误 */
	private Integer code;

	/** 提示信息 */
	private String message;

	/** 返回的数据（可为任意对象） */
	private T data;

	/** 时间戳（ISO 格式） */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime timestamp = LocalDateTime.now();

	// ========== 构造私有化，使用静态工厂方法 ==========

	private CustomMessage(Integer code, String message, T data) {
		this.code = code;
		this.message = message;
		this.data = data;
		// timestamp 自动初始化
	}

	// ========== 静态工厂方法 ==========

	public static <T> CustomMessage<T> success() {
		return new CustomMessage<>(200, "操作成功", null);
	}

	public static <T> CustomMessage<T> success(T data) {
		return new CustomMessage<>(200, "操作成功", data);
	}

	public static <T> CustomMessage<T> success(String message, T data) {
		return new CustomMessage<>(200, message, data);
	}

	public static <T> CustomMessage<T> success(Integer code, String message, T data) {
		return new CustomMessage<>(code, message, data);
	}

	public static <T> CustomMessage<T> error(String message) {
		return new CustomMessage<>(500, message, null);
	}

	public static <T> CustomMessage<T> error(Integer code, String message) {
		return new CustomMessage<>(code, message, null);
	}

	public static <T> CustomMessage<T> error(Integer code, String message, T data) {
		return new CustomMessage<>(code, message, data);
	}

	public static <T> CustomMessage<T> fail(String message) {
		return error(400, message);
	}
}
