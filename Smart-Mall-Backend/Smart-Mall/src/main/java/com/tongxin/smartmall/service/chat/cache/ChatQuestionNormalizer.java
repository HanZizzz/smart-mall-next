package com.tongxin.smartmall.service.chat.cache;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 用户问题归一化，用于 FAQ / AI 缓存 key
 */
@Component
public class ChatQuestionNormalizer {

	private static final Pattern PUNCTUATION = Pattern.compile("[\\p{Punct}\\p{IsPunctuation}]+");

	public String normalize(String question) {
		if (question == null) {
			return "";
		}
		String trimmed = question.trim().toLowerCase(Locale.ROOT);
		String noPunct = PUNCTUATION.matcher(trimmed).replaceAll("");
		return noPunct.replaceAll("\\s+", "");
	}

	public String md5Hex(String input) {
		try {
			MessageDigest digest = MessageDigest.getInstance("MD5");
			byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(hash.length * 2);
			for (byte b : hash) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("MD5 not available", e);
		}
	}

	public String faqCacheHash(String question) {
		return md5Hex(normalize(question));
	}

	public String aiCacheHash(String systemPrompt, String question) {
		String combined = (systemPrompt == null ? "" : systemPrompt) + "|" + normalize(question);
		return md5Hex(combined);
	}
}
