package com.tongxin.smartmall.domain.http;

import org.springframework.http.HttpHeaders;
import org.springframework.lang.Nullable;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;

/**
 * 原 HttpEntity
 * @param <T>
 */
public class ResponseEntity<T> {
	public static final ResponseEntity<?> EMPTY;
	private final HttpHeaders headers;
	@Nullable
	private final T body;

	protected ResponseEntity() {
		this((T) null, (MultiValueMap)null);
	}

	public ResponseEntity(T body) {
		this(body, (MultiValueMap)null);
	}

	public ResponseEntity(MultiValueMap<String, String> headers) {
		this((T) null, headers);
	}

	public ResponseEntity(@Nullable T body, @Nullable MultiValueMap<String, String> headers) {
		this.body = body;
		this.headers = HttpHeaders.readOnlyHttpHeaders((MultiValueMap)(headers != null ? headers : new HttpHeaders()));
	}

	public HttpHeaders getHeaders() {
		return this.headers;
	}

	@Nullable
	public T getBody() {
		return this.body;
	}

	public boolean hasBody() {
		return this.body != null;
	}

	public boolean equals(@Nullable Object other) {
		if (this == other) {
			return true;
		} else if (other != null && other.getClass() == this.getClass()) {
			ResponseEntity<?> otherEntity = (ResponseEntity)other;
			return ObjectUtils.nullSafeEquals(this.headers, otherEntity.headers) && ObjectUtils.nullSafeEquals(this.body, otherEntity.body);
		} else {
			return false;
		}
	}

	public int hashCode() {
		return ObjectUtils.nullSafeHash(new Object[]{this.headers, this.body});
	}

	public String toString() {
		StringBuilder builder = new StringBuilder("<");
		if (this.body != null) {
			builder.append(this.body);
			builder.append(',');
		}

		builder.append(this.headers);
		builder.append('>');
		return builder.toString();
	}

	static {
		EMPTY = new ResponseEntity(HttpHeaders.EMPTY);
	}
}
