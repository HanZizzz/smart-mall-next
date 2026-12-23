package com.tongxin.smartmall.domain.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.Assert;

import java.io.Serializable;

/**
 * 原 HttpStatusCode
 */
public sealed interface HttpResponseStatusCode extends Serializable permits DefaultHttpResponseStatusCode, HttpResponseStatus {
	int value();

	boolean is1xxInformational();

	boolean is2xxSuccessful();

	boolean is3xxRedirection();

	boolean is4xxClientError();

	boolean is5xxServerError();

	boolean isError();

	default boolean isSameCodeAs(HttpResponseStatusCode other) {
		return this.value() == other.value();
	}

	static HttpResponseStatusCode valueOf(int code) {
		Assert.isTrue(code >= 100 && code <= 999, () -> {
			return "Status code '" + code + "' should be a three-digit positive integer";
		});
		HttpResponseStatus status = HttpResponseStatus.resolve(code);
		return (HttpResponseStatusCode)(status != null ? status : new DefaultHttpResponseStatusCode(code));
	}
}
