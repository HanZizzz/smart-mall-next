package com.tongxin.smartmall.domain.http;

import org.springframework.http.HttpStatusCode;
import org.springframework.lang.Nullable;

import java.io.Serializable;

/**
 * 原 DefaultHttpStatusCode
 */
final public class DefaultHttpResponseStatusCode implements HttpResponseStatusCode, Comparable<HttpStatusCode>, Serializable {
	private static final long serialVersionUID = 7017664779360718111L;
	private final int value;

	public DefaultHttpResponseStatusCode(int value) {
		this.value = value;
	}

	public int value() {
		return this.value;
	}

	public boolean is1xxInformational() {
		return this.hundreds() == 1;
	}

	public boolean is2xxSuccessful() {
		return this.hundreds() == 2;
	}

	public boolean is3xxRedirection() {
		return this.hundreds() == 3;
	}

	public boolean is4xxClientError() {
		return this.hundreds() == 4;
	}

	public boolean is5xxServerError() {
		return this.hundreds() == 5;
	}

	public boolean isError() {
		int hundreds = this.hundreds();
		return hundreds == 4 || hundreds == 5;
	}

	private int hundreds() {
		return this.value / 100;
	}

	public int compareTo(HttpStatusCode other) {
		return Integer.compare(this.value, other.value());
	}

	public boolean equals(@Nullable Object other) {
		boolean var10000;
		if (this != other) {
			label26: {
				if (other instanceof HttpStatusCode) {
					HttpStatusCode that = (HttpStatusCode)other;
					if (this.value == that.value()) {
						break label26;
					}
				}

				var10000 = false;
				return var10000;
			}
		}

		var10000 = true;
		return var10000;
	}

	public int hashCode() {
		return this.value;
	}

	public String toString() {
		return Integer.toString(this.value);
	}
}
