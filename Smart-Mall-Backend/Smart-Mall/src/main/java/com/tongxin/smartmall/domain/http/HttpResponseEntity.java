package com.tongxin.smartmall.domain.http;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;

import java.net.URI;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 原 ResponseEntity
 * @param
 */
public class HttpResponseEntity<T> extends ResponseEntity<T> {
	private final HttpResponseStatusCode status;

	public HttpResponseEntity(HttpResponseStatusCode status) {
		this((T) null, (MultiValueMap) null, status);
	}

	public HttpResponseEntity(@Nullable T body, HttpResponseStatusCode status) {
		this(body, (MultiValueMap)null, (HttpResponseStatus) status);
	}

	public HttpResponseEntity(MultiValueMap<String, String> headers, HttpResponseStatusCode status) {
		this((T) null, headers, status);
	}

	public HttpResponseEntity(@Nullable T body, @Nullable MultiValueMap<String, String> headers, int rawStatus) {
		this(body, headers, HttpResponseStatusCode.valueOf(rawStatus));
	}

	public HttpResponseEntity(@Nullable T body, @Nullable MultiValueMap<String, String> headers, HttpResponseStatusCode statusCode) {
		super(body, headers);
		Assert.notNull(statusCode, "HttpStatusCode must not be null");
		this.status = statusCode;
	}

	public HttpResponseStatusCode getStatusCode() {
		return this.status;
	}

	@Deprecated(
			since = "6.0"
	)
	public int getStatusCodeValue() {
		return this.getStatusCode().value();
	}

	public boolean equals(@Nullable Object other) {
		if (this == other) {
			return true;
		} else if (!super.equals(other)) {
			return false;
		} else {
			boolean var10000;
			if (other instanceof HttpResponseEntity) {
				HttpResponseEntity<?> otherEntity = (HttpResponseEntity)other;
				if (ObjectUtils.nullSafeEquals(this.status, otherEntity.status)) {
					var10000 = true;
					return var10000;
				}
			}

			var10000 = false;
			return var10000;
		}
	}

	public int hashCode() {
		return 29 * super.hashCode() + ObjectUtils.nullSafeHashCode(this.status);
	}

	public String toString() {
		StringBuilder builder = new StringBuilder("<");
		builder.append(this.status);
		HttpResponseStatusCode var3 = this.status;
		if (var3 instanceof HttpResponseStatus httpStatus) {
			builder.append(' ');
			builder.append(httpStatus.getReasonPhrase());
		}

		builder.append(',');
		T body = this.getBody();
		HttpHeaders headers = this.getHeaders();
		if (body != null) {
			builder.append(body);
			builder.append(',');
		}

		builder.append(headers);
		builder.append('>');
		return builder.toString();
	}

	public String toJsonStr(){
		try {
			ObjectMapper mapper = new ObjectMapper()
					.setSerializationInclusion(JsonInclude.Include.NON_NULL);

			ObjectNode root = mapper.createObjectNode();

			// headers
			root.set("headers", mapper.valueToTree(getHeaders()));

			// body
			root.put("body", getBody() == null ? null : getBody().toString());

			// 获取状态名
			root.put("statusCode", getStatusCode() instanceof Enum
					? ((Enum<?>) getStatusCode()).name()
					: getStatusCode().toString());

			// 响应码
			root.put("statusCodeValue", getStatusCode().value());

			return mapper.writeValueAsString(root);
		} catch (Exception e) {
			return "{\"headers\":{},\"body\":null,\"statusCode\":\"INTERNAL_SERVER_ERROR\",\"statusCodeValue\":500}";
		}
	}


	public static BodyBuilder status(HttpResponseStatusCode status) {
		Assert.notNull(status, "HttpStatusCode must not be null");
		return new DefaultBuilder(status);
	}

	public static BodyBuilder status(int status) {
		return new DefaultBuilder(status);
	}

	public static BodyBuilder ok() {
		return status(HttpResponseStatus.OK);
	}

	public static <T> HttpResponseEntity<T> ok(@Nullable T body) {
		return (HttpResponseEntity<T>) ok().body(body);
	}

	public static <T> HttpResponseEntity<T> of(Optional<T> body) {
		Assert.notNull(body, "Body must not be null");
		return (HttpResponseEntity) body.map(HttpResponseEntity::ok).orElseGet(() -> {
			return (HttpResponseEntity<T>) notFound().build();
		});
	}

	public static HeadersBuilder<?> of(final ProblemDetail body) {
		return new DefaultBuilder(body.getStatus()) {
			public <T> HttpResponseEntity<T> build() {
				return (HttpResponseEntity<T>) this.body(body);
			}
		};
	}

	public static <T> ResponseEntity<T> ofNullable(@Nullable T body) {
		return body == null ? notFound().build() : ok(body);
	}

	public static BodyBuilder created(URI location) {
		return (BodyBuilder)status(HttpResponseStatus.CREATED).location(location);
	}

	public static BodyBuilder accepted() {
		return status(HttpResponseStatus.ACCEPTED);
	}

	public static HeadersBuilder<?> noContent() {
		return status(HttpResponseStatus.NO_CONTENT);
	}

	public static BodyBuilder badRequest() {
		return status(HttpResponseStatus.BAD_REQUEST);
	}

	public static HeadersBuilder<?> notFound() {
		return status(HttpResponseStatus.NOT_FOUND);
	}

	public static BodyBuilder unprocessableEntity() {
		return status(HttpResponseStatus.UNPROCESSABLE_ENTITY);
	}

	public static BodyBuilder internalServerError() {
		return status(HttpResponseStatus.INTERNAL_SERVER_ERROR);
	}

	private static class DefaultBuilder implements BodyBuilder {
		private final HttpResponseStatusCode statusCode;
		private final HttpHeaders headers;

		public DefaultBuilder(int statusCode) {
			this(HttpResponseStatusCode.valueOf(statusCode));
		}

		public DefaultBuilder(HttpResponseStatusCode statusCode) {
			this.headers = new HttpHeaders();
			this.statusCode = statusCode;
		}

		public BodyBuilder header(String headerName, String... headerValues) {
			String[] var3 = headerValues;
			int var4 = headerValues.length;

			for(int var5 = 0; var5 < var4; ++var5) {
				String headerValue = var3[var5];
				this.headers.add(headerName, headerValue);
			}

			return this;
		}

		public BodyBuilder headers(@Nullable HttpHeaders headers) {
			if (headers != null) {
				this.headers.putAll(headers);
			}

			return this;
		}

		public BodyBuilder headers(Consumer<HttpHeaders> headersConsumer) {
			headersConsumer.accept(this.headers);
			return this;
		}

		public BodyBuilder allow(HttpMethod... allowedMethods) {
			this.headers.setAllow(new LinkedHashSet(Arrays.asList(allowedMethods)));
			return this;
		}

		public BodyBuilder contentLength(long contentLength) {
			this.headers.setContentLength(contentLength);
			return this;
		}

		public BodyBuilder contentType(MediaType contentType) {
			this.headers.setContentType(contentType);
			return this;
		}

		public BodyBuilder eTag(@Nullable String tag) {
			this.headers.setETag(tag);
			return this;
		}

		public BodyBuilder lastModified(ZonedDateTime date) {
			this.headers.setLastModified(date);
			return this;
		}

		public BodyBuilder lastModified(Instant date) {
			this.headers.setLastModified(date);
			return this;
		}

		public BodyBuilder lastModified(long date) {
			this.headers.setLastModified(date);
			return this;
		}

		public BodyBuilder location(URI location) {
			this.headers.setLocation(location);
			return this;
		}

		public BodyBuilder cacheControl(CacheControl cacheControl) {
			this.headers.setCacheControl(cacheControl);
			return this;
		}

		public BodyBuilder varyBy(String... requestHeaders) {
			this.headers.setVary(Arrays.asList(requestHeaders));
			return this;
		}

		public <T> HttpResponseEntity<T> build() {
			return this.body((T) null);
		}

		public <T> HttpResponseEntity<T> body(@Nullable T body) {
			return new HttpResponseEntity(body, this.headers, this.statusCode);
		}
	}

	public interface BodyBuilder extends HeadersBuilder<BodyBuilder> {
		BodyBuilder contentLength(long contentLength);

		BodyBuilder contentType(MediaType contentType);

		<T> HttpResponseEntity<T> body(@Nullable T body);
	}

	public interface HeadersBuilder<B extends HeadersBuilder<B>> {
		B header(String headerName, String... headerValues);

		B headers(@Nullable HttpHeaders headers);

		B headers(Consumer<HttpHeaders> headersConsumer);

		B allow(HttpMethod... allowedMethods);

		B eTag(@Nullable String etag);

		B lastModified(ZonedDateTime lastModified);

		B lastModified(Instant lastModified);

		B lastModified(long lastModified);

		B location(URI location);

		B cacheControl(CacheControl cacheControl);

		B varyBy(String... requestHeaders);

		<T> HttpResponseEntity<T> build();
	}
}
