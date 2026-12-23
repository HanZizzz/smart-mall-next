package com.tongxin.smartmall.domain.http;

import lombok.Getter;
import org.springframework.lang.Nullable;

/**
 * 原 HttpStatus
 */
public enum HttpResponseStatus implements HttpResponseStatusCode{
	CONTINUE(100, Series.INFORMATIONAL, "继续"),
	SWITCHING_PROTOCOLS(101, Series.INFORMATIONAL, "切换协议"),
	PROCESSING(102, Series.INFORMATIONAL, "Processing"),
	CHECKPOINT(103, Series.INFORMATIONAL, "Checkpoint"),
	OK(200, Series.SUCCESSFUL, "请求成功"),
	CREATED(201, Series.SUCCESSFUL, "已创建"),
	ACCEPTED(202, Series.SUCCESSFUL, "已接受"),
	NON_AUTHORITATIVE_INFORMATION(203, Series.SUCCESSFUL, "非授权信息"),
	NO_CONTENT(204, Series.SUCCESSFUL, "无内容"),
	RESET_CONTENT(205, Series.SUCCESSFUL, "重置内容"),
	PARTIAL_CONTENT(206, Series.SUCCESSFUL, "部分内容"),
	MULTI_STATUS(207, Series.SUCCESSFUL, "Multi-Status"),
	ALREADY_REPORTED(208, Series.SUCCESSFUL, "Already Reported"),
	IM_USED(226, Series.SUCCESSFUL, "IM Used"),
	MULTIPLE_CHOICES(300, Series.REDIRECTION, "多种选择"),
	MOVED_PERMANENTLY(301, Series.REDIRECTION, "永久移动"),
	FOUND(302, Series.REDIRECTION, "临时移动"),
	SEE_OTHER(303, Series.REDIRECTION, "查看其它地址"),
	NOT_MODIFIED(304, Series.REDIRECTION, "未修改"),
	/** @deprecated */
	@Deprecated
	USE_PROXY(305, Series.REDIRECTION, "使用代理"),
	TEMPORARY_REDIRECT(307, Series.REDIRECTION, "临时重定向"),
	PERMANENT_REDIRECT(308, Series.REDIRECTION, "Permanent Redirect"),
	BAD_REQUEST(400, Series.CLIENT_ERROR, "请求错误"),
	UNAUTHORIZED(401, Series.CLIENT_ERROR, "未授权"),
	PAYMENT_REQUIRED(402, Series.CLIENT_ERROR, "需要付款"),
	FORBIDDEN(403, Series.CLIENT_ERROR, "禁止"),
	NOT_FOUND(404, Series.CLIENT_ERROR, "未找到"),
	METHOD_NOT_ALLOWED(405, Series.CLIENT_ERROR, "方法不允许"),
	NOT_ACCEPTABLE(406, Series.CLIENT_ERROR, "不接受"),
	PROXY_AUTHENTICATION_REQUIRED(407, Series.CLIENT_ERROR, "需要代理授权"),
	REQUEST_TIMEOUT(408, Series.CLIENT_ERROR, "请求超时"),
	CONFLICT(409, Series.CLIENT_ERROR, "冲突"),
	GONE(410, Series.CLIENT_ERROR, "已删除"),
	LENGTH_REQUIRED(411, Series.CLIENT_ERROR, "需要有效长度"),
	PRECONDITION_FAILED(412, Series.CLIENT_ERROR, "未满足前提条件"),
	PAYLOAD_TOO_LARGE(413, Series.CLIENT_ERROR, "请求实体过大"),
	URI_TOO_LONG(414, Series.CLIENT_ERROR, "URI过长"),
	UNSUPPORTED_MEDIA_TYPE(415, Series.CLIENT_ERROR, "不支持的媒体类型"),
	REQUESTED_RANGE_NOT_SATISFIABLE(416, Series.CLIENT_ERROR, "请求范围不符合要求"),
	EXPECTATION_FAILED(417, Series.CLIENT_ERROR, "未满足期望值"),
	I_AM_A_TEAPOT(418, Series.CLIENT_ERROR, "我是茶壶"),
	/** @deprecated */
	@Deprecated
	INSUFFICIENT_SPACE_ON_RESOURCE(419, Series.CLIENT_ERROR, "Insufficient Space On Resource"),
	/** @deprecated */
	@Deprecated
	METHOD_FAILURE(420, Series.CLIENT_ERROR, "Method Failure"),
	/** @deprecated */
	@Deprecated
	DESTINATION_LOCKED(421, Series.CLIENT_ERROR, "误导请求"),
	UNPROCESSABLE_ENTITY(422, Series.CLIENT_ERROR, "无法处理的实体"),
	LOCKED(423, Series.CLIENT_ERROR, "已锁定"),
	FAILED_DEPENDENCY(424, Series.CLIENT_ERROR, "依赖关系失败"),
	TOO_EARLY(425, Series.CLIENT_ERROR, "过早"),
	UPGRADE_REQUIRED(426, Series.CLIENT_ERROR, "需要升级"),
	PRECONDITION_REQUIRED(428, Series.CLIENT_ERROR, "要求先决条件"),
	TOO_MANY_REQUESTS(429, Series.CLIENT_ERROR, "请求过多"),
	REQUEST_HEADER_FIELDS_TOO_LARGE(431, Series.CLIENT_ERROR, "请求头字段太大"),
	UNAVAILABLE_FOR_LEGAL_REASONS(451, Series.CLIENT_ERROR, "因法律原因不可用"),
	INTERNAL_SERVER_ERROR(500, Series.SERVER_ERROR, "服务器内部错误"),
	NOT_IMPLEMENTED(501, Series.SERVER_ERROR, "尚未实施"),
	BAD_GATEWAY(502, Series.SERVER_ERROR, "错误网关"),
	SERVICE_UNAVAILABLE(503, Series.SERVER_ERROR, "服务不可用"),
	GATEWAY_TIMEOUT(504, Series.SERVER_ERROR, "网关超时"),
	HTTP_VERSION_NOT_SUPPORTED(505, Series.SERVER_ERROR, "HTTP版本不受支持"),
	VARIANT_ALSO_NEGOTIATES(506, Series.SERVER_ERROR, "服务器存在内部配置错误"),
	INSUFFICIENT_STORAGE(507, Series.SERVER_ERROR, "存储空间不足"),
	LOOP_DETECTED(508, Series.SERVER_ERROR, "检测到循环"),
	BANDWIDTH_LIMIT_EXCEEDED(509, Series.SERVER_ERROR, "Bandwidth Limit Exceeded"),
	NOT_EXTENDED(510, Series.SERVER_ERROR, "未扩展"),
	NETWORK_AUTHENTICATION_REQUIRED(511, Series.SERVER_ERROR, "网络认证需要");

	private static final HttpResponseStatus[] VALUES = values();
	private final int value;
	private final Series series;
	private final String reasonPhrase;

	private HttpResponseStatus(int value, Series series, String reasonPhrase) {
		this.value = value;
		this.series = series;
		this.reasonPhrase = reasonPhrase;
	}

	public int value() {
		return this.value;
	}

	public Series series() {
		return this.series;
	}

	public String getReasonPhrase() {
		return this.reasonPhrase;
	}

	public boolean is1xxInformational() {
		return this.series() == Series.INFORMATIONAL;
	}

	public boolean is2xxSuccessful() {
		return this.series() == Series.SUCCESSFUL;
	}

	public boolean is3xxRedirection() {
		return this.series() == Series.REDIRECTION;
	}

	public boolean is4xxClientError() {
		return this.series() == Series.CLIENT_ERROR;
	}

	public boolean is5xxServerError() {
		return this.series() == Series.SERVER_ERROR;
	}

	public boolean isError() {
		return this.is4xxClientError() || this.is5xxServerError();
	}

	public String toString() {
		return this.value + " " + this.name();
	}

	public static HttpResponseStatus valueOf(int statusCode) {
		HttpResponseStatus status = resolve(statusCode);
		if (status == null) {
			throw new IllegalArgumentException("No matching constant for [" + statusCode + "]");
		} else {
			return status;
		}
	}

	@Nullable
	public static HttpResponseStatus resolve(int statusCode) {
		HttpResponseStatus[] var1 = VALUES;
		int var2 = var1.length;

		for(int var3 = 0; var3 < var2; ++var3) {
			HttpResponseStatus status = var1[var3];
			if (status.value == statusCode) {
				return status;
			}
		}

		return null;
	}

	public static enum Series {
		INFORMATIONAL(1),
		SUCCESSFUL(2),
		REDIRECTION(3),
		CLIENT_ERROR(4),
		SERVER_ERROR(5);

		private final int value;

		private Series(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		/** @deprecated */
		@Deprecated
		public static Series valueOf(HttpResponseStatus status) {
			return status.series;
		}

		public static Series valueOf(int statusCode) {
			Series series = resolve(statusCode);
			if (series == null) {
				throw new IllegalArgumentException("No matching constant for [" + statusCode + "]");
			} else {
				return series;
			}
		}

		@Nullable
		public static Series resolve(int statusCode) {
			int seriesCode = statusCode / 100;
			Series[] var2 = values();
			int var3 = var2.length;

			for(int var4 = 0; var4 < var3; ++var4) {
				Series series = var2[var4];
				if (series.value == seriesCode) {
					return series;
				}
			}

			return null;
		}
	}
}
