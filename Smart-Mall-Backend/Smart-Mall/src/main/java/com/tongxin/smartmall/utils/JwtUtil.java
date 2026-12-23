package com.tongxin.smartmall.utils;

import com.tongxin.smartmall.common.constants.UtilsExMessages;
import com.tongxin.smartmall.utils.config.JwtConfig;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * @Title: JwtUtil
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/1/25 10:05
 * @Description: JWT工具类（RS256 非对称签名，从 PEM 文件加载密钥）
 */
@Component
public class JwtUtil {

	private final PrivateKey privateKey;
	private final PublicKey publicKey;
	private final long expirationTime; // 毫秒

	/**
	 * 构造方法注入 PEM 文件路径和过期时间
	 */
	public JwtUtil(
			@Value("${jwt.private-key-path}") Resource privateKeyResource,
			@Value("${jwt.public-key-path}") Resource publicKeyResource,
			@Value("${jwt.expiration}") String expiration) {

		try {
			this.privateKey = loadPrivateKeyFromPem(privateKeyResource);
			this.publicKey = loadPublicKeyFromPem(publicKeyResource);
			this.expirationTime = parseExpirationTime(expiration);
//			log.info("JWT工具类（RS256）初始化成功 | 过期时间：{} → {} 毫秒", expiration, this.expirationTime);
		} catch (Exception e) {
//			log.error(UtilsExMessages.JWT_INITIALIZATION_FAILED.getMessage(), e);
			throw new IllegalStateException(UtilsExMessages.JWT_INITIALIZATION_FAILED, e);
		}
	}

	/**
	 * 从 Resource 加载 PKCS#8 格式的私钥（PEM）
	 */
	private PrivateKey loadPrivateKeyFromPem(Resource resource) throws Exception {
		String pemContent = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
		String base64Key = pemContent
				.replace("-----BEGIN PRIVATE KEY-----", "")
				.replace("-----END PRIVATE KEY-----", "")
				.replaceAll("\\s+", ""); // 移除所有空白字符（包括换行、空格）

		byte[] keyBytes = java.util.Base64.getDecoder().decode(base64Key);
		PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		return keyFactory.generatePrivate(spec);
	}

	/**
	 * 从 Resource 加载 X.509 格式的公钥（PEM）
	 */
	private PublicKey loadPublicKeyFromPem(Resource resource) throws Exception {
		String pemContent = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
		String base64Key = pemContent
				.replace("-----BEGIN PUBLIC KEY-----", "")
				.replace("-----END PUBLIC KEY-----", "")
				.replaceAll("\\s+", "");

		byte[] keyBytes = java.util.Base64.getDecoder().decode(base64Key);
		X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		return keyFactory.generatePublic(spec);
	}

	/**
	 * 解析灵活的过期时间格式（7d / 2h / 30m / 60s / 604800000）
	 */
	private long parseExpirationTime(String expiration) {
		if (expiration == null || expiration.trim().isEmpty()) {
//			log.warn("JWT 过期时间为空，使用默认 7 天");
			return JwtConfig.DEFAULT_EXPIRATION;
		}

		String exp = expiration.trim().toLowerCase();
		try {
			String numPart = exp.replaceAll("[^0-9]", "");
			String unitPart = exp.replaceAll("[0-9]", "");

			if (unitPart.isEmpty()) {
				return Long.parseLong(numPart); // 直接是毫秒数
			}

			long num = Long.parseLong(numPart);
			return switch (unitPart) {
				case "d" -> num * 24 * 60 * 60 * 1000L;
				case "h" -> num * 60 * 60 * 1000L;
				case "m" -> num * 60 * 1000L;
				case "s" -> num * 1000L;
				default -> {
//					log.warn("未知时间单位 '{}'，按毫秒处理", unitPart);
					yield Long.parseLong(exp);
				}
			};
		} catch (NumberFormatException e) {
			// JWT 过期时间解析失败，使用默认 7 天
			return JwtConfig.DEFAULT_EXPIRATION;
		}
	}

	// ==================== JWT 核心方法 ====================

	/**
	 * 生成 Token（带自定义 claims）
	 */
	public String generateToken(String subject, Map<String, Object> claims) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.setSubject(subject)
				.addClaims(claims)
				.setIssuedAt(new Date(now))
				.setExpiration(new Date(now + expirationTime))
				.signWith(privateKey, SignatureAlgorithm.RS256)
				.compact();
	}

	/**
	 * 生成 Token（仅 subject）
	 */
	public String generateToken(String subject) {
		return generateToken(subject, null);
	}

	/**
	 * 验证 Token 是否有效（未过期 + 签名正确）
	 */
	public boolean validateToken(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (Exception e) {
//			log.debug("JWT 验证失败: {}", e.getMessage());
			return false;
		}
	}

	/**
	 * 解析 Claims（会抛出异常）
	 */
	public Claims parseClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(publicKey)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	/**
	 * 通用提取 claim 方法
	 */
	// 提取任意类型的 claim 值
	public <T> T getClaimFromToken(String token, Function<Claims, T> resolver) {
		return resolver.apply(parseClaims(token));
	}

	// 获取主体
	public String getSubject(String token) {
		return getClaimFromToken(token, Claims::getSubject);
	}

	// 获取过期时间
	public Date getExpirationDate(String token) {
		return getClaimFromToken(token, Claims::getExpiration);
	}

	// 判断是否过期
	public boolean isTokenExpired(String token) {
		return getExpirationDate(token).before(new Date());
	}
}